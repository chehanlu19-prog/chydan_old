package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.github.shyiko.mysql.binlog.BinaryLogFileReader;
import com.github.shyiko.mysql.binlog.event.Event;
import com.github.shyiko.mysql.binlog.event.deserialization.ChecksumType;
import com.github.shyiko.mysql.binlog.event.deserialization.EventDeserializer;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

public class BinlogTest {

    public static void main(String[] args) throws IOException {
//        String filePath = "C:\\Users\\Administrator\\Desktop\\woopay\\binlog.000009";
//        File binlogFile = new File(filePath);
//        EventDeserializer eventDeserializer = new EventDeserializer();
//        eventDeserializer.setChecksumType(ChecksumType.CRC32);
//        BinaryLogFileReader reader = new BinaryLogFileReader(binlogFile, eventDeserializer);
//        try {
//            for (Event event; (event = reader.readEvent()) != null; ) {
//                FileUtils.write(new File("C:\\Users\\Administrator\\Desktop\\woopay\\log.000009"), event.toString(), "UTF-8", true);
//            }
//        } finally {
//            reader.close();
//        }



    }
}