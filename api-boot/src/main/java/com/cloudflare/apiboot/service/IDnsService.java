package com.cloudflare.apiboot.service;

import com.cloudflare.apiboot.vo.DnsVo;

import java.util.List;

/**
 * @Description: TODO
 * @author: fwl
 * @date: 2025年12月19日 18:41
 */
public interface IDnsService {

    public String listDnsRecords() throws Exception;

    public void updateCname(String name, String target, boolean proxied) throws Exception;

    public List<DnsVo> getCname(String name) throws Exception;

    void delegateToHuaweiDns(String name) throws Exception;
}
