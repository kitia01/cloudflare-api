package com.cloudflare.apiboot.client;

import com.alibaba.fastjson.JSONObject;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @Description: TODO
 * @author: fwl
 * @date: 2025年12月19日 18:54
 */
@Component
public class CloudflareClient {

    @Value("${cloudflare.api}")
    private String api;

    @Value("${cloudflare.zoneId}")
    private String zoneId;

    @Value("${cloudflare.token}")
    private String token;

    private final OkHttpClient client = new OkHttpClient();

    private Request.Builder auth(Request.Builder builder) {
        return builder
                .addHeader("Authorization", "Bearer " + token)
                .addHeader("Content-Type", "application/json");
    }

    /**
     * 查询cloudflare的DNS是否存在
     * @param name
     * @param type
     * @return
     * @throws Exception
     */
    public JSONObject listRecord(String name, String type) throws Exception {
        HttpUrl url = HttpUrl.parse(api + "/zones/" + zoneId + "/dns_records")
                .newBuilder()
                .addQueryParameter("name", name)
                .addQueryParameter("type", type)
                .build();

        Request request = auth(new Request.Builder().url(url)).get().build();
        try (Response resp = client.newCall(request).execute()) {
            return JSONObject.parseObject(resp.body().string());
        }
    }

    /**
     * 新建DNS
     * @param body
     * @return
     * @throws Exception
     */
    public JSONObject createRecord(JSONObject body) throws Exception {
        Request request = auth(
                new Request.Builder()
                        .url(api + "/zones/" + zoneId + "/dns_records")
        ).post(RequestBody.create(
                body.toJSONString(),
                MediaType.parse("application/json")
        )).build();

        try (Response resp = client.newCall(request).execute()) {
            return JSONObject.parseObject(resp.body().string());
        }
    }

    /**
     * 修改DNS
     * @param id
     * @param body
     * @return
     * @throws Exception
     */
    public JSONObject updateRecord(String id, JSONObject body) throws Exception {
        Request request = auth(
                new Request.Builder()
                        .url(api + "/zones/" + zoneId + "/dns_records/" + id)
        ).put(RequestBody.create(
                body.toJSONString(),
                MediaType.parse("application/json")
        )).build();

        try (Response resp = client.newCall(request).execute()) {
            return JSONObject.parseObject(resp.body().string());
        }
    }

}
