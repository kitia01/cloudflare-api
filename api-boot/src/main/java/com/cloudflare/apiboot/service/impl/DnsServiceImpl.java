package com.cloudflare.apiboot.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.cloudflare.apiboot.client.CloudflareClient;
import com.cloudflare.apiboot.service.IDnsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description: TODO
 * @author: fwl
 * @date: 2025年12月19日 19:17
 */
@Service("dnsService")
public class DnsServiceImpl implements IDnsService {

    @Autowired
    private CloudflareClient cf;

    @Override
    public void updateCname(String name, String target, boolean proxied) throws Exception {
        JSONObject list = cf.listRecord(name, "CNAME");
        JSONObject body = new JSONObject();
        body.put("type", "CNAME");
        body.put("name", name);
        body.put("content", target);
        body.put("ttl", 1);
        body.put("proxied", proxied);

        if (list.getJSONArray("result").isEmpty()) {
            cf.createRecord(body);
        } else {
            String id = list.getJSONArray("result").getJSONObject(0).getString("id");
            cf.updateRecord(id, body);
        }
    }
}
