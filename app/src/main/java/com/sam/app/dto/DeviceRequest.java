package com.sam.app.dto;

public record DeviceRequest(String deviceId,
                            String readingType,
                            Double numericValue) {

}
