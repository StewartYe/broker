package vip.bitcove.nexus.core.exception;

import lombok.Getter;

@Getter
public enum ErrorMsg {

    ORDER_TYPE_ERROR(1, "订单类型错误", "Illegal order type", "訂單類型錯誤"),
    AUTH_FAILED(2, "认证失败", "Authentication failed", "認證失敗"),
    BALANCE_LACKING(3, "余额不足", "Insufficient balance", "餘額不足"),
    PERMIT_DENY(4, "权限不足", "Access denied", "權限不足"),
    DATA_IMPERFECT(5, "数据不完整", "Incompatible request", "數據不完整"),
    FIAT_NOT_SUPPORTED(6, "法币不支持", "OTC not supported", "法幣不支持"),
    ACCOUNT_NOT_FOUND(7, "未找到账户", "Account not found", "未找到賬戶"),
    ACCOUNT_TYPE_ERROR(8, "账户类型错误", "Account error", "賬戶類型錯誤"),
    ACCOUNT_NOT_FOUND_OR_BALANCE_LACK(9, "账户不存在，或余额不足", "Account error", "賬戶不存在，或餘額不足"),
    ORDER_NOT_FOUND(10, "未找到订单", "Order not found", "未找到訂單"),
    ORDER_STATUS_ERROR(11, "订单状态错误", "Illegal order status", "訂單狀態錯誤"),
    ACCOUNT_LIST_QUERY_ERROR(12, "账户列表查询失败", "Retrieving account failed", "賬戶列表查詢失敗"),
    SYSTEM_ERROR(14, "系统错误", "System error", "系統錯誤"),
    SYMBOL_NOT_OPENING(15, "交易对未开盘", "Symbol closed", "交易對未開盤"),
    MARKET_ORDER_NOT_SUPPORTED(16, "暂不支持市价单", "Market order disabled", "暫不支持市價單"),
    PRECISION_ERROR(17, "精度错误", "Illegal number scale", "精度錯誤"),
    ORDER_MIN_AMOUNT_ERROR(18, "最小挂单量错误", "Quantity error", "最小掛單量錯誤"),
    REQUEST_LOGIN(19, "请登录", "Authentication failed", "請登錄"),
    SAME_ACCOUNT_TRANSFER_NOT_SUPPORT(20, "同类型账户不能转账", "Illegal account type", "同類型賬戶不能轉賬"),
    TRANS_TO_EX_ERROR(21, "转账失败", "Transfer failed", "轉賬失敗"),
    TRANSFER_PRECISION_ERROR(22, "精度过大，最高8位小数", "Number scale out of range", "精度過大，最高8位小數"),
    ORG_MAX_REQUEST_TIMES_ERROR(23, "请求频率过高", "Maximum request limit exceed", "請求頻率過高"),
    TRANSFER_AMOUNT_ERROR(24, "转账数量错误", "Illegal transfer quantity", "轉賬數量錯誤"),
    NOT_FOUND(404, "NOT FOUND", "未找到", "未找到"),
    SIGNATURE_CHECK_ERROR(25, "签名错误", "Authentication failed", "簽名錯誤"),
    WITHDRAW_FAILED(26, "提现失败", "Withdraw failed", "提現失敗"),
    CURRENCY_NOT_FOUND(27, "币种未找到", "Illegal currency", "幣種未找到"),
    DUPLICATE_USE_VERIFY_INFO(28, "重复使用验证结果", "Request denied", "重複使用驗證結果"),
    DEPOSIT_WITHDRAW_DISABLED(29, "充提未开放", "Withdraw temporarily closed", "充提未開放"),
    CREATE_WALLET_ADDRESS_ERROR(30, "获取钱包地址出错", "Retrieving wallet address failed", "獲取錢包地址出錯"),
    WITHDRAW_AMOUNT_ERROR(31, "提现金额错误", "Illegal withdraw quantity", "提現金額錯誤"),
    INVALID_LOCKING_TIME(32, "锁定时间错误", "Illegal locking date", "鎖定時間錯誤"),
    PARAMETER_ERROR(33, "参数错误", "Illegal parameters", "參數錯誤"),
    WALLET_ADDRESS_ERROR(34, "钱包地址格式错误", "Illegal address format", "錢包地址格式錯誤"),
    WITHDRAW_AMOUNT_PERCISION_ERROR(35, "提现精度错误", "Number scale out of range", "提現精度錯誤"),
    SUBSCRIBE_OUT_OF_DATE(36, "认购未开放", "Subscription closed", "Subscription closed"),
    REDEEM_OUT_OF_DATE(37, "赎回未开放", "Redeem closed", "Redeem closed"),
    INVALID_SUBSCRIBE_AMOUNT(38, "认购数量错误", "Invalid subscription", "Invalid subscription"),
    URL_ERROR(39, "请求路径错误", "Url error", "請求路徑錯誤"),
    SHARE_ONGOIN(40, "分红正在处理", "分红正在处理", "分红正在处理"),
    SHARE_SEQ_EXISTS(41, "分红序列已存在", "分红序列已存在", "分红序列已存在"),
    FUND_NO_SUBSCRIPTION(42, "基金没有认购", "基金没有认购", "基金没有认购"),
    FUND_NOT_EXISTS(43, "基金不存在", "基金不存在", "基金不存在"),
    NETWORK_ERROR(44, "网络错误", "network error", "網絡錯誤"),
    DATA_FORMAT_ERROR(45, "数据格式错误", "wrong data format", "數據格式錯誤"),
    HTTP_METHOD_ERROR(46, "http方法错误", "wrong http method", "http方法錯誤"),
    RISK_LEVEL_ERROR(47, "风险承受能力不足", "Insufficient risk bearing capacity", "風險承受能力不足"),
    SYSTEM_BALANCE_LACKING(48, "系统余额不足", "System insufficient balance", "系統餘額不足"),
    LIMIT_ERROR(49, "认购配额不足", "subscribe limit error", "認購配額不足"),
    PRICE_EXCEED_INCREASE_DECREASE(50, "价格超过涨跌幅", "price exceed increase or decrease", "價格超過漲跌幅"),
    NOT_HAVE_DEPOSIT_IN_30DAYS(51, "最近30天无充值", "have no deposit in 30 days", "最近30天无充值"),
    TODAY_SIGNED(52, "今日已签到", "had siginined today", "今日已签到"),
    SYSTEM_BUSY(53, "系统繁忙，稍后再试", "System busy", "系统繁忙，稍后再试"),
    MIN_AMOUNT_ERROR(54, "最小挂单量错误,最小量为: %s", "Quantity error, the minimal quantity is %s", "最小挂单量錯誤,最小量为: %s"),
    SCALE_ERROR(55, "精度太大", "decimals is too long", "精度错误"),
    KEY_EXPRIED(56, "api key 过期", "the api key is expired!", "api key 过期"),
    TIMESTAMP_ERROR(57, "时间戳格式错误", "the format of timestamp is error", "时间戳格式错误"),
    REQUEST_EXIPIRED(58, "请求过期", "request(timestamp) is expired", "请求过期"),
    WALLET_ERROR(59, "钱包类型错误", "wallet type error", "钱包类型错误");
    final int code;
    String zhCN;
    String zhHK;
    String enUS;

    ErrorMsg(int code, String zhCN, String enUS, String zhHK) {
        this.code = code;
        this.zhHK = zhHK;
        this.zhCN = zhCN;
        this.enUS = enUS;
    }

    public int getCode() {
        return code;
    }
}
