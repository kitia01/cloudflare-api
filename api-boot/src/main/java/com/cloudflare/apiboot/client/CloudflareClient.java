package com.cloudflare.apiboot.client;

import com.alibaba.fastjson.JSONObject;
import com.cloudflare.apiboot.vo.CloudflareResponse;
import com.cloudflare.apiboot.vo.DnsVo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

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
     * 获取 DNS 列表
     */
    public String listDnsRecords() throws Exception {
        Request request = new Request.Builder()
                .url(api + "/zones/" + zoneId + "/dns_records")
                .addHeader("Authorization", "Bearer " + token)
                .addHeader("Content-Type", "application/json")
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("Cloudflare API error: " + response);
            }
            return response.body().string();
        }
    }

    public List<DnsVo> listDnsByName(String name, String type) throws Exception {
        HttpUrl url = HttpUrl.parse(api + "/zones/" + zoneId + "/dns_records")
                .newBuilder()
                .addQueryParameter("name", name)
                .addQueryParameter("type", type)
                .build();

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + token)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("Cloudflare API error: " + response);
            }
            String boby = response.body().string();

            ObjectMapper objectMapper = new ObjectMapper();

            CloudflareResponse<List<DnsVo>> listCloudflareResponse = objectMapper.readValue(boby, new TypeReference<CloudflareResponse<List<DnsVo>>>() {
            });

            if (!listCloudflareResponse.isSuccess()){
                throw new IllegalStateException("Cloudflare API error: " + listCloudflareResponse.getErrors());
            }

            return listCloudflareResponse.getResult();
        }
    }


    /**
     * 查询cloudflare的DNS是否存在
     * @param name
     * @param type
     * @return
     * @throws Exception
     */
    public JSONObject ifExist(String name, String type) throws Exception {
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

    /**
     * 删除记录
     * @param recordId
     * @throws Exception
     */
    public void deleteRecord(String recordId) throws Exception {

        Request request = new Request.Builder()
                .url(api + "/zones/" + zoneId + "/dns_records/" + recordId)
                .delete()
                .addHeader("Authorization", "Bearer " + token)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {

            if (!response.isSuccessful()) {
                throw new IllegalStateException("删除 DNS 记录失败，HTTP: " + response.code());
            }

            String body = response.body().string();

            ObjectMapper objectMapper = new ObjectMapper();

            CloudflareResponse<Object> cfResp =
                    objectMapper.readValue(
                            body,
                            new TypeReference<CloudflareResponse<Object>>() {}
                    );

            if (!cfResp.isSuccess()) {
                throw new IllegalStateException("Cloudflare 删除 DNS 失败: " + cfResp.getErrors());
            }
        }
    }

    /**
     * 创建NS记录
     * @param name
     * @param content
     * @return
     * @throws Exception
     */
    public DnsVo createNS(String name, String content) throws Exception {

        String json = """
        {
          "type": "NS",
          "name": "%s",
          "content": "%s",
          "ttl": 1,
          "proxied": false
        }
        """.formatted(name, content);

        Request request = new Request.Builder()
                .url(api + "/zones/" + zoneId + "/dns_records")
                .post(RequestBody.create(
                        json,
                        MediaType.parse("application/json")
                ))
                .addHeader("Authorization", "Bearer " + token)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {

            if (!response.isSuccessful()) {
                throw new IllegalStateException("创建 NS 失败，HTTP: " + response.code());
            }

            String body = response.body().string();

            ObjectMapper objectMapper = new ObjectMapper();

            CloudflareResponse<DnsVo> cfResp =
                    objectMapper.readValue(
                            body,
                            new TypeReference<CloudflareResponse<DnsVo>>() {}
                    );

            if (!cfResp.isSuccess()) {
                throw new IllegalStateException("Cloudflare 创建 NS 失败: " + cfResp.getErrors());
            }

             return cfResp.getResult();
          }
    }

}
