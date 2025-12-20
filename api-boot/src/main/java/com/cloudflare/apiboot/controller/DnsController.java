package com.cloudflare.apiboot.controller;

import com.cloudflare.apiboot.client.CloudflareClient;
import com.cloudflare.apiboot.service.IDnsService;
import com.cloudflare.apiboot.vo.DnsVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Description: TODO
 * @author: fwl
 * @date: 2025年12月19日 18:38
 */
@RestController
@RequestMapping("/dns")
public class DnsController {

    @Autowired
    private IDnsService dnsService;

    /**
     * 分页查询所有列表
     * @return
     * @throws Exception
     */
    @GetMapping("/listDnsRecords")
    public String listDnsRecords()throws Exception {
        String result = dnsService.listDnsRecords();
        if (null != result){
            return result;
        }else {
            return "";
        }
    }

    /**
     * 查询一条记录
     * @param name
     * @return
     * @throws Exception
     */
    @GetMapping("/listByName")
    public List<DnsVo> getCname(@RequestParam String name) throws Exception {
        return dnsService.getCname(name);
    }

    /**
     * 更新记录
     * @param name
     * @param target
     * @param proxied
     * @return
     * @throws Exception
     */
    @PostMapping("/updateCname")
    public String updateCname(@RequestParam String name, @RequestParam String target, @RequestParam(defaultValue = "false") boolean proxied) throws Exception {
        dnsService.updateCname(name, target, proxied);
        return "ok";
    }

    /**
     * 将子域名 DNS 委派给华为云
     * @param name
     * @return
     * @throws Exception
     */
    @PostMapping("/delegate/huawei")
    public String delegateToHuawei(@RequestParam String name) throws Exception {
        dnsService.delegateToHuaweiDns(name);
        return "ok";
    }
}
