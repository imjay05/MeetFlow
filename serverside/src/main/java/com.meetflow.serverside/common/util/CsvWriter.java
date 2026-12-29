package com.meetflow.serverside.common.util;

import java.nio.charset.StandardCharsets;

public final class CsvWriter {
    private final StringBuilder sb = new StringBuilder("\uFEFF");

    public CsvWriter row(Object... cells) {
        for (int i = 0; i < cells.length; i++) { 
            if (i > 0){
                sb.append(','); 
            }

            sb.append(escape(cells[i])); 
        }

        sb.append("\r\n");
        return this;
    }

    public byte[] bytes() { 
        return sb.toString()
                 .getBytes(StandardCharsets.UTF_8); 
    }

    static String escape(Object v) {
        if (v == null){
            return "";
        }
        
        String s = v.toString();
        
        if (!(v instanceof Number) && !s.isEmpty() && "=+-@\t\r".indexOf(s.charAt(0)) >= 0){ 
            s = "'" + s;
        }
        
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")){
            s = "\"" + s.replace("\"", "\"\"") + "\"";
        }
        
        return s;
    }
}
