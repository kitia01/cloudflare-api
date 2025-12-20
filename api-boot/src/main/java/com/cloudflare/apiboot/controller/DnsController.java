package com.cloudflare.apiboot.controller;

import com.cloudflare.apiboot.service.IDnsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description: TODO
 * @author: fwl
 * @date: 2025年12月19日 18:38
 */
@RestController
public class DnsController {

    @Autowired
    private IDnsService dnsService;

    @PostMapping("/cname")
    public String cname(
            @RequestParam String name,
            @RequestParam String target,
            @RequestParam(defaultValue = "false") boolean proxied
    ) throws Exception {
        dnsService.updateCname(name, target, proxied);
        return "ok";
    }

}
