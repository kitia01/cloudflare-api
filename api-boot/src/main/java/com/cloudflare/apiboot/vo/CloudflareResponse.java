package com.cloudflare.apiboot.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * @Description: TODO
 * @author: fwl
 * @date: 2025年12月20日 10:40
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CloudflareResponse<T> {

    private boolean success;

    private List<Object> errors;

    private List<Object> messages;

    private T result;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<Object> getErrors() {
        return errors;
    }

    public void setErrors(List<Object> errors) {
        this.errors = errors;
    }

    public List<Object> getMessages() {
        return messages;
    }

    public void setMessages(List<Object> messages) {
        this.messages = messages;
    }

    public T getResult() {
        return result;
    }

    public void setResult(T result) {
        this.result = result;
    }
}
