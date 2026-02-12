package com.emmanuel.authenicationapi.utils;

import org.springframework.http.ResponseEntity;

public class ApiUtils {
    public static ResponseEntity<ResponseBody> apiRespose(ResponseBody responseBody){
        return ResponseEntity.status(responseBody.getStatusCode()).body(responseBody);
    }
}
