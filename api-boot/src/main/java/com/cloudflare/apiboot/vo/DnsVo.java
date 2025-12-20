package com.cloudflare.apiboot.vo;

import java.io.Serializable;

/**
 * @Description: TODO
 * @author: fwl
 * @date: 2025年12月19日 18:50
 */
public class DnsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String apiName;

    private String apiValue;

    private String zoneId;

    private String token;
}
