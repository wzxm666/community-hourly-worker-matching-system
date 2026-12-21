package com.hkms.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hkms.config.HkProperties;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 地址 → 经纬度（腾讯位置服务 WebService 地理编码）
 * <p>
 * 钟点工只填"接单中心地址"，后端自动换算成经纬度存库，
 * 订单匹配时再用经纬度算距离，前端不需要碰地图。
 * 腾讯接口不可用（没配 Key / 超量 / 网络异常）时，退化为按"广州 11 区"区中心定位。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TencentMapGeocoder {

    private final HkProperties properties;
    private final ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    /** 兜底：广州 11 区中心坐标（与居民地址自动定位保持一致） */
    private static final Map<String, double[]> DISTRICT_COORDS = new LinkedHashMap<>();

    static {
        DISTRICT_COORDS.put("越秀", new double[]{113.2668, 23.1291});
        DISTRICT_COORDS.put("海珠", new double[]{113.3170, 23.0838});
        DISTRICT_COORDS.put("荔湾", new double[]{113.2442, 23.1259});
        DISTRICT_COORDS.put("天河", new double[]{113.3612, 23.1247});
        DISTRICT_COORDS.put("白云", new double[]{113.2731, 23.1575});
        DISTRICT_COORDS.put("黄埔", new double[]{113.4597, 23.1065});
        DISTRICT_COORDS.put("番禺", new double[]{113.3844, 22.9376});
        DISTRICT_COORDS.put("花都", new double[]{113.2202, 23.4042});
        DISTRICT_COORDS.put("南沙", new double[]{113.5252, 22.8015});
        DISTRICT_COORDS.put("从化", new double[]{113.5867, 23.5487});
        DISTRICT_COORDS.put("增城", new double[]{113.8296, 23.2607});
    }

    /**
     * 把中文地址解析成 [经度, 纬度]
     */
    public BigDecimal[] geocode(String address) {
        if (address == null || address.isBlank()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "请填写接单中心地址");
        }
        String addr = address.trim();

        // 1. 先走腾讯地图地理编码，解析出精确坐标
        double[] point = geocodeByTencent(addr);
        if (point != null) {
            return new BigDecimal[]{BigDecimal.valueOf(point[0]).setScale(6, java.math.RoundingMode.HALF_UP),
                    BigDecimal.valueOf(point[1]).setScale(6, java.math.RoundingMode.HALF_UP)};
        }

        // 2. 腾讯接口不可用时，退化为按区中心定位（只能算个大概）
        for (Map.Entry<String, double[]> entry : DISTRICT_COORDS.entrySet()) {
            if (addr.contains(entry.getKey())) {
                return new BigDecimal[]{BigDecimal.valueOf(entry.getValue()[0]),
                        BigDecimal.valueOf(entry.getValue()[1])};
            }
        }
        throw new BizException(ErrorCode.PARAM_ERROR,
                "地址解析失败，请填写更完整的地址（如：广州市增城区荔城街XX路XX号）");
    }

    /** 调用腾讯地理编码接口，失败返回 null */
    private double[] geocodeByTencent(String address) {
        String key = properties.getTencentMap().getKey();
        if (key == null || key.isBlank()) {
            log.warn("未配置腾讯地图 Key，地址解析改用区中心兜底");
            return null;
        }
        try {
            String url = "https://apis.map.qq.com/ws/geocoder/v1/?address="
                    + URLEncoder.encode(address, StandardCharsets.UTF_8) + "&key=" + key;
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JsonNode root = objectMapper.readTree(response.body());
            int status = root.path("status").asInt(-1);
            if (status == 0) {
                JsonNode loc = root.path("result").path("location");
                if (loc.has("lng") && loc.has("lat")) {
                    return new double[]{loc.path("lng").asDouble(), loc.path("lat").asDouble()};
                }
            }
            log.warn("腾讯地图地址解析失败，status={}，message={}", status, root.path("message").asText(""));
        } catch (Exception e) {
            log.warn("腾讯地图地址解析异常：{}", e.getMessage());
        }
        return null;
    }

    // ================== 美团式定位：关键词联想 / 经纬度转地址 / IP 定位 ==================

    /**
     * 地址关键词联想（像美团搜地点一样）：返回 [{title, address, lng, lat}]
     * 接口失败返回空列表，不影响用户手动输入完整地址保存
     */
    public java.util.List<Map<String, Object>> suggest(String keyword) {
        java.util.List<Map<String, Object>> list = new java.util.ArrayList<>();
        if (keyword == null || keyword.isBlank()) {
            return list;
        }
        String key = properties.getTencentMap().getKey();
        if (key == null || key.isBlank()) {
            return list;
        }
        try {
            String url = "https://apis.map.qq.com/ws/place/v1/suggestion/?keyword="
                    + URLEncoder.encode(keyword.trim(), StandardCharsets.UTF_8)
                    + "&region=" + URLEncoder.encode("广州", StandardCharsets.UTF_8)
                    + "&region_fix=1&page_size=8&key=" + key;
            JsonNode root = getJson(url);
            int status = root.path("status").asInt(-1);
            if (status == 0) {
                for (JsonNode item : root.path("data")) {
                    JsonNode loc = item.path("location");
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("title", item.path("title").asText(""));
                    m.put("address", item.path("address").asText(""));
                    m.put("lng", loc.path("lng").asDouble());
                    m.put("lat", loc.path("lat").asDouble());
                    list.add(m);
                }
            } else {
                log.warn("腾讯地图地点联想失败，status={}，message={}", status, root.path("message").asText(""));
            }
        } catch (Exception e) {
            log.warn("腾讯地图地点联想异常：{}", e.getMessage());
        }
        return list;
    }

    /**
     * 经纬度 → 中文地址（浏览器定位后用）
     */
    public Map<String, Object> locate(double lng, double lat) {
        String key = properties.getTencentMap().getKey();
        if (key != null && !key.isBlank()) {
            try {
                String url = "https://apis.map.qq.com/ws/geocoder/v1/?location="
                        + lat + "," + lng + "&key=" + key;
                JsonNode root = getJson(url);
                if (root.path("status").asInt(-1) == 0) {
                    JsonNode r = root.path("result");
                    String addr = r.path("formatted_addresses").path("recommend").asText("");
                    if (addr.isBlank()) {
                        addr = r.path("address").asText("");
                    }
                    if (!addr.isBlank()) {
                        Map<String, Object> m = new LinkedHashMap<>();
                        m.put("address", addr);
                        m.put("lng", lng);
                        m.put("lat", lat);
                        return m;
                    }
                } else {
                    log.warn("腾讯地图逆地址解析失败，status={}，message={}",
                            root.path("status").asInt(-1), root.path("message").asText(""));
                }
            } catch (Exception e) {
                log.warn("腾讯地图逆地址解析异常：{}", e.getMessage());
            }
        }
        throw new BizException(ErrorCode.PARAM_ERROR, "定位失败，请手动输入地址");
    }

    /**
     * IP 定位（浏览器拿不到权限时的兜底）：返回 {address, lng, lat}
     */
    public Map<String, Object> locateByIp() {
        String key = properties.getTencentMap().getKey();
        if (key != null && !key.isBlank()) {
            try {
                JsonNode root = getJson("https://apis.map.qq.com/ws/location/v1/ip?key=" + key);
                if (root.path("status").asInt(-1) == 0) {
                    JsonNode r = root.path("result");
                    JsonNode ad = r.path("ad_info");
                    String addr = ad.path("province").asText("") + ad.path("city").asText("")
                            + ad.path("district").asText("");
                    JsonNode loc = r.path("location");
                    if (!addr.isBlank() && loc.has("lng") && loc.has("lat")) {
                        Map<String, Object> m = new LinkedHashMap<>();
                        m.put("address", addr);
                        m.put("lng", loc.path("lng").asDouble());
                        m.put("lat", loc.path("lat").asDouble());
                        return m;
                    }
                }
            } catch (Exception e) {
                log.warn("腾讯地图 IP 定位异常：{}", e.getMessage());
            }
        }
        throw new BizException(ErrorCode.PARAM_ERROR, "定位失败，请手动输入地址");
    }

    private JsonNode getJson(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return objectMapper.readTree(response.body());
    }
}