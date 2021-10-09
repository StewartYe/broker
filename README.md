# nexus-broker


指令序列

```
mysql-schema：f_id, f_cmd, f_status, f_timestamp

f_cmd(json)
    cmd: u32,    
    order_id: Option<u64>,
    user_id: Option<u64>,    
    base: Option<u32>,
    quote: Option<u32>,
    currency: Option<u32>,
    vol: Option<Decimal>,
    amount: Option<Decimal>,
    price: Option<Decimal>,
    base_precision: Option<u32>,
    quote_precision: Option<u32>,
    taker_fee: Option<Decimal>,
    maker_fee: Option<Decimal>,
    min_amount: Option<Decimal>,
    min_vol: Option<Decimal>,
    enable_market_order: Option<bool>,

ASK_LIMIT | BID_LIMIT =>
    require:            
      base,quote,user_id,order_id,price,amount;
      price/amount is positive;
      order_id exists;
      (base/quote) symbol exsits and open;
       
CANCEL =>
    require:
      base,quote,user_id,order_id;
      order_id exists;
      order_id belongs to user_id;
      (base/quote) symbol exsits and open;
            
TRANSFER_OUT | TRANSFER_IN => 
    require:
      user_id,currency,amount
     
```
      
二进制协议(通信双方一致):

```
header(8bytes）
req_id(8bytes）
payload

header = | 0x0316 | len | checksum | mask |
           2bytes  2bytes  2bytes   2bytes
每帧payload最大64k


mask = 0b0000_0000_0000_0000
最低位为0：没有下一帧，当前payload就是完整的一帧
mask = 0b0000_0000_0000_0001
最低位为1：有下一帧，当前payload不完整

payload: 使用json序列化
```
            
