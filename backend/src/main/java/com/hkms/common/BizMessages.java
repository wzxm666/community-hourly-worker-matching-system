package com.hkms.common;

/**
 * 业务提示文案常量。
 * <p>
 * 为什么要单独一个类：错误文案以前散落在各个 Service 里（"手机号已注册"、"验证码不能为空"…），
 * 改一句话要全项目搜字符串，还容易出现同一个含义两种写法。集中到这里以后：
 * 1. 前端提示语统一，产品改文案只动一个文件；
 * 2. Service 里只写 BizMessages.PHONE_EXISTS，一眼能看出这是业务约定，不是随手编的话；
 * 3. 和 ErrorCode 分工清晰——ErrorCode 管"错误码 + 通用含义"，这里管"具体场景怎么说"。
 * <p>
 * 注意：这里只放文案，不放错误码。新增一种错误（要前端做不同处理的），才去 ErrorCode 加码。
 */
public final class BizMessages {

    private BizMessages() {
    }

    // ---------- 认证 ----------
    /** 手机号重复 */
    public static final String PHONE_EXISTS = "手机号已注册";
    /** 注册身份不在白名单 */
    public static final String ROLE_INVALID = "注册身份不合法";
    /** 模拟验证码为空 */
    public static final String SMS_CODE_EMPTY = "验证码不能为空";
    /** 登录失败（手机号不存在、密码错、账号禁用统一用这句，防手机号枚举） */
    public static final String LOGIN_FAILED = "手机号或密码错误";

    // ---------- 居民地址 ----------
    /** 地址不是本人的或已被删除 */
    public static final String ADDRESS_NOT_FOUND = "地址不存在";
    /** 发布需求时选的地址不是自己的 */
    public static final String ADDRESS_REQUIRED = "服务地址不存在，请先在「我的地址」新增";

    // ---------- 需求 ----------
    /** 一个服务项目都没选 */
    public static final String SKILL_REQUIRED = "请至少选择一个服务项目";
    /** 服务项目 ID 在字典表里查不到 */
    public static final String SKILL_INVALID = "存在无效的服务项目";
    /** 服务项目重复添加（钟点工保存技能时） */
    public static final String SKILL_DUPLICATED = "同一服务项目不能重复添加";
    /** 开始时间早于当前时间 */
    public static final String DEMAND_START_IN_PAST = "服务开始时间需晚于当前时间";
    /** 结束时间早于等于开始时间 */
    public static final String DEMAND_END_BEFORE_START = "服务结束时间需晚于开始时间";
    /** 需求不存在（或不属于当前用户） */
    public static final String DEMAND_NOT_FOUND = "需求不存在";
    /** 需求已不是待接单状态，不能再选人 */
    public static final String DEMAND_NOT_PENDING = "该需求已不是待接单状态";
    /** 并发抢单失败：条件更新影响 0 行 */
    public static final String DEMAND_TAKEN = "手慢了，该需求已被其他钟点工接走";
    /** 分布式锁没抢到：同一需求正在被其他请求处理 */
    public static final String LOCK_BUSY = "当前操作人数较多，请稍后再试";
    /** 需求没有关联服务项目，算不出金额 */
    public static final String DEMAND_NO_SKILL = "需求缺少服务项目";

    // ---------- 订单 ----------
    /** 订单不存在（或不属于当前用户） */
    public static final String ORDER_NOT_FOUND = "订单不存在";
    /** 一条需求只能生成一个订单 */
    public static final String ORDER_ALREADY_EXISTS = "该需求已生成订单，请到订单页查看";
    /** 乐观锁兜底：状态被别人改过 */
    public static final String ORDER_STATUS_CHANGED = "订单状态已变化，请刷新后重试";
    /** 当前状态不能取消 */
    public static final String ORDER_CANCEL_DENIED = "当前订单状态不支持取消";
    /** 当前状态不能确认完成 */
    public static final String ORDER_FINISH_DENIED = "当前订单状态不支持确认完成";
    /** 只有待服务才能开始服务 */
    public static final String ORDER_START_DENIED = "只有待服务的订单才能开始服务";
    /** 只有服务中才能提交完成 */
    public static final String ORDER_COMPLETE_DENIED = "只有服务中的订单才能提交完成";
    /** 订单已完成才能评价 */
    public static final String ORDER_NOT_FINISHED = "订单完成后才能评价";
    /** 一单一评 */
    public static final String ORDER_ALREADY_REVIEWED = "该订单已评价过，不能重复评价";
    /** 当前账号不是钟点工 */
    public static final String NOT_WORKER = "当前账号不是钟点工";

    // ---------- 支付 ----------
    /** 只有待支付的订单才能付款 */
    public static final String ORDER_NOT_UNPAID = "该订单不是待支付状态，无需重复支付";

    // ---------- 钟点工资质 ----------
    /** 还没填过实名档案 */
    public static final String WORKER_PROFILE_MISSING = "请先完善资质信息";
    /** 档案不存在（管理员审核时） */
    public static final String WORKER_PROFILE_NOT_FOUND = "钟点工档案不存在";
    /** 档案还没建就要提交健康证/技能/时段/半径 */
    public static final String WORKER_PROFILE_REQUIRED = "请先在「基本资料」填写实名信息";
    /** 审核未通过，不能进大厅、接单、被下单 */
    public static final String WORKER_NOT_APPROVED = "资质未通过审核，暂不能接单";
    /** 下单时选中的钟点工没通过审核 */
    public static final String WORKER_QUALIFICATION_INVALID = "该钟点工资质未通过审核";
    /** 健康证日期早于今天 */
    public static final String HEALTH_CERT_EXPIRED = "健康证已过期，请填写有效证件";
    /** 驳回必须写原因 */
    public static final String AUDIT_REMARK_REQUIRED = "驳回时必须填写审核意见";
    /** 同一星期的两个时段有交集 */
    public static final String SCHEDULE_OVERLAP = "同一星期的时段不能重叠";

    // ---------- 需要拼参数的文案（数量、序号这类） ----------

    /** 服务项目超出上限，如：服务项目最多选择 5 项 */
    public static String skillLimit(int max) {
        return "服务项目最多选择 " + max + " 项";
    }

    /** 第几个时段起止不合法，如：第 2 个时段的结束时间需晚于开始时间 */
    public static String scheduleOrder(int index) {
        return "第 " + index + " 个时段的结束时间需晚于开始时间";
    }
}
