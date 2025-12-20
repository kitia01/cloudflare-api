package com.cloudflare.apiboot.service;

import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: TODO
 * @author: fwl
 * @date: 2025年12月19日 18:41
 */
public interface IDnsService {

    public void updateCname(String name, String target, boolean proxied) throws Exception;
}
