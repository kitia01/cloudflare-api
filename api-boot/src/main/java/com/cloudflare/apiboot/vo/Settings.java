package com.cloudflare.apiboot.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @Description: TODO
 * @author: fwl
 * @date: 2025年12月20日 10:31
 */
public class Settings {

    @JsonProperty("flatten_cname")
    private Boolean flattenCname;

    public Boolean getFlattenCname() {
        return flattenCname;
    }

    public void setFlattenCname(Boolean flattenCname) {
        this.flattenCname = flattenCname;
    }
}
