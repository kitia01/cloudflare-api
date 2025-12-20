package com.cloudflare.apiboot.vo;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @Description: TODO
 * @author: fwl
 * @date: 2025年12月19日 18:50
 */
public class DnsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;

    private String name;

    private String type;

    private String content;

    private String proxiable;

    private String proxied;

    private Integer ttl;

    private Settings settings;

    private Map<String, Object> meta;

    private String comment;

    private List<String> tags;

    private String created_on;

    private String modified_on;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getProxiable() {
        return proxiable;
    }

    public void setProxiable(String proxiable) {
        this.proxiable = proxiable;
    }

    public String getProxied() {
        return proxied;
    }

    public void setProxied(String proxied) {
        this.proxied = proxied;
    }

    public Integer getTtl() {
        return ttl;
    }

    public void setTtl(Integer ttl) {
        this.ttl = ttl;
    }

    public Settings getSettings() {
        return settings;
    }

    public void setSettings(Settings settings) {
        this.settings = settings;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public void setMeta(Map<String, Object> meta) {
        this.meta = meta;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public String getCreated_on() {
        return created_on;
    }

    public void setCreated_on(String created_on) {
        this.created_on = created_on;
    }

    public String getModified_on() {
        return modified_on;
    }

    public void setModified_on(String modified_on) {
        this.modified_on = modified_on;
    }
}