package vip.bitcove.nexus.web;

import com.alibaba.fastjson.JSONObject;
import okhttp3.*;
import org.springframework.util.StringUtils;
import vip.bitcove.nexus.web.component.HMAC;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class testhac256 {

    public static void main(String[] args) {
        String secretKey = "SDhCXajsiCMZNPpj";
        String address = "5DP9v3V9xpcEVmpXCW8shBidYj9r6yBPUUwaPXEtFYxb4ftv";
        Long time = System.currentTimeMillis()/1000;

        OkHttpClient client = new OkHttpClient();
        HashMap<String, Object> map = new HashMap<>();
        map.put("amount", 122.11);
        map.put("symbol", "wethusdt");
        map.put("type", 1);
        map.put("price", 11.1);
        StringBuffer sb = new StringBuffer();
        List<String> keyList = new ArrayList<>();
        map.keySet().forEach(k -> {
            keyList.add(k);
        });
        Collections.sort(keyList);
        keyList.forEach(k -> {
            sb.append(map.get(k)).append(",");
        });
        String s = sb.toString().substring(0, sb.length() - 1);
        System.out.println(s);

        List<String> signContentList = new ArrayList<>();

        signContentList.add(secretKey);
        signContentList.add(time+"");
        signContentList.add("/v3/order");

        if(!StringUtils.isEmpty(s))  //it can be null, if request do not bring request body.
            signContentList.add(s);
        String signContent = String.join(",", signContentList);
        System.out.println(signContent);

        //get the signature
        String sign = "";
        try {
            sign = HMAC.hmacSha256Encrypt(secretKey,signContent);
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println(sign);
        RequestBody body = RequestBody.create(MediaType.parse("application/json"), JSONObject.toJSONString(map));

        String url = "https://test-api.fxdx.finance/v3/order";
        Request request = new Request.Builder().url(url)
                .addHeader("X-Signature", sign)
                .addHeader("X-Address", address)
                .addHeader("X-Timestamp", time+"")
                .post(body)
                .build();
        try {
            Response response = client.newCall(request).execute();
            System.out.println(response.body().string());
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
