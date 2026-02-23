package com.project.antifraud.importer;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class CsvReader implements Closeable{
    private final BufferedReader reader;
    private final Map<String,Integer> headerIndex;
    private final String[] headers;

    private CsvReader(BufferedReader reader)throws IOException{
        this.reader=reader;
        String headerLine =reader.readLine();
        if ( headerLine == null){
            throw new IOException("CSV missing header row");
        }
        List<String> headerValues = parseLine(headerLine,-1);
        this.headers=headerValues.toArray(new String[0]);
        Map<String,Integer> tmp = new HashMap<>();
        
            for ( int i=0; i < headers.length;i++){
                tmp.put(headers[i],i);
            }
            this.headerIndex = Collections.unmodifiableMap(tmp);
        
    }
    public static CsvReader open(Path path)throws IOException{
        return new CsvReader(Files.newBufferedReader(path));
    }
    public CsvRow read()throws IOException{
        String line = reader.readLine();
        if (line == null){
            return null;
        }
        List<String> values = parseLine(line, headers.length);
    return new CsvRow(values, headerIndex);
    }
    @Override
    public void close()throws IOException{
        reader.close();
    }
    static List<String>parseLine(String line, int expectedColumns){
        if (line == null){
            return Collections.emptyList();
        }
        List<String> values = new ArrayList<>(expectedColumns > 0 ? expectedColumns :16);
        StringBuilder current= new StringBuilder();
        boolean inQuotes =false;
        for (int i=0; i<line.length();i++){
            char c=line.charAt(i);
            if (inQuotes){
                if (c== '"'){
                    if (i+1 <line.length() && line.charAt(i+1) == '"'){
                        current.append('"');
                        i++;
                    }else{
                        inQuotes=false;
                    }
                }else{
                    current.append(c);
                }
            }else{
                if ( c=='"'){
                    inQuotes=true;
                }else if ( c== ','){
                    values.add(current.toString());
                    current.setLength(0);
                }else{
                    current.append(c);
                }
            }
        }
        values.add(current.toString());
        if (expectedColumns > 0 && values.size() < expectedColumns){
            for (int i=values.size();i < expectedColumns;i++){
                values.add("");
            }
        }
        return values;
    }
    public static final class CsvRow implements  IeeeFieldMapper.RowView{
        private final List<String> values;
        private final Map<String,Integer> headerIndex;
        private  CsvRow(List<String>values,Map<String,Integer>headerIndex){
            this.values=values;
            this.headerIndex=headerIndex;
        }
        public String get(String column){
            Integer idx =headerIndex.get(column);
            if (idx==null|| idx<0||idx>= values.size()){
                return null;
            }
            String value=values.get(idx);
            if (value ==null){
                return null;
            }
            value =value.trim();
            return value.isEmpty() ? null :value;
        }
    }

           
}