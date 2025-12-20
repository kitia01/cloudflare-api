package com.cloudflare.apiboot.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.cloudflare.apiboot.client.CloudflareClient;
import com.cloudflare.apiboot.service.IDnsService;
import com.cloudflare.apiboot.vo.DnsVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: TODO
 * @author: fwl
 * @date: 2025年12月19日 19:17
 */
@Service("dnsService")
public class DnsServiceImpl implements IDnsService {

    @Autowired
    private CloudflareClient cf;

    private static final List<String> HUAWEI_NS = List.of(
            "ns1.huaweicloud-dns.net",
            "ns1.huaweicloud-dns.com",
            "ns1.huaweicloud-dns.cn",
            "ns1.huaweicloud-dns.org"
    );

    @Override
    public String listDnsRecords() throws Exception {
        return cf.listDnsRecords();
    }

    @Override
    public void updateCname(String name, String target, boolean proxied) throws Exception {
        JSONObject list = cf.ifExist(name, "CNAME");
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

    @Override
    public List<DnsVo> getCname(String name) throws Exception {
        List<DnsVo> cname = cf.listDnsByName(name, "CNAME");
        return cname;
    }

    @Override
    public void delegateToHuaweiDns(String name) throws Exception {
        //查询该域名下的所有 DNS 记录
        List<DnsVo> records = cf.listDnsByName(name,"CNAME");

        if (records == null || records.isEmpty()) {
            throw new IllegalStateException("未找到任何 DNS 记录: " + name);
        }

        //找到原始 CNAME 记录
        List<DnsVo> cnameList = records.stream()
                .filter(r -> "CNAME".equalsIgnoreCase(r.getType()))
                .collect(Collectors.toList());

        if (cnameList.size() != 1) {
            throw new IllegalStateException("期望 1 条 CNAME，实际找到 " + cnameList.size());
        }

        DnsVo cnameRecord = cnameList.get(0);

        //查询是否已存在 NS
        List<DnsVo> existingNs = records.stream()
                .filter(r -> "NS".equalsIgnoreCase(r.getType()))
                .collect(Collectors.toList());

        List<String> existingNsValues = existingNs.stream()
                .map(DnsVo::getContent)
                .collect(Collectors.toList());

        //创建缺失的 NS
        try {
            for (String ns : HUAWEI_NS) {
                if (!existingNsValues.contains(ns)) {
                    cf.createNS(name, ns);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        //再次查询，校验 NS 是否创建成功
        List<DnsVo> nsAfterCreate = cf.listDnsByName(name, "NS").stream()
                .filter(r -> "NS".equalsIgnoreCase(r.getType()))
                .collect(Collectors.toList());

        List<String> nsValuesAfter = nsAfterCreate.stream()
                .map(DnsVo::getContent)
                .collect(Collectors.toList());

        for (String ns : HUAWEI_NS) {
            if (!nsValuesAfter.contains(ns)) {
                throw new IllegalStateException("NS 创建失败: " + ns);
            }
        }

        //删除原始 CNAME（最后一步）
        cf.deleteRecord(cnameRecord.getId());
    }

}
