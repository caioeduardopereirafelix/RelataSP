package com.br.relatasp.model;

import java.io.InputStream;


public record StoredPhoto(String id, String contentType, long size, InputStream content) {
}
