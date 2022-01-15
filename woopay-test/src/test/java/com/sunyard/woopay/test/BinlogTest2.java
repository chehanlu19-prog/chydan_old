package com.sunyard.woopay.test;

import com.github.shyiko.mysql.binlog.BinaryLogFileReader;
import com.github.shyiko.mysql.binlog.event.Event;
import com.github.shyiko.mysql.binlog.event.deserialization.ChecksumType;
import com.github.shyiko.mysql.binlog.event.deserialization.EventDeserializer;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

public class BinlogTest2 {

    public static void main(String[] args) throws IOException {
        String filePath = "F:\\02_企业支付\\binlog.000010";
        String toPath = "F:\\02_企业支付\\binlog.000010.log.7";
        File binlogFile = new File(filePath);
        EventDeserializer eventDeserializer = new EventDeserializer();
        eventDeserializer.setChecksumType(ChecksumType.CRC32);
        BinaryLogFileReader reader = new BinaryLogFileReader(binlogFile, eventDeserializer);
        long start = System.currentTimeMillis();
        PrintWriter pw = new PrintWriter(new File(toPath));
        try {
            StringBuffer sb = new StringBuffer();
            int count = 0;
            for (Event event; (event = reader.readEvent()) != null; ) {
                sb.append(event.toString());
                count++;
                if (count == 1) {
                    pw.print(sb.toString());
                    pw.flush();
                    sb = new StringBuffer();
                    count = 0;
                }

            }
            if (sb.length() > 0) {
                pw.print(sb.toString());
            }
            pw.flush();
        } finally {
            reader.close();
            pw.close();
        }
        long end = System.currentTimeMillis();
        long times = (end - start) / 1000;
        System.out.println("处理用时:" + times + "秒");
    }
}