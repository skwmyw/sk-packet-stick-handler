package com.my.handler;

import java.util.ArrayList;
import java.util.List;

/**
 * 粘包处理器（基于消息头 + 消息体 + byte 数组实现）
 */
public class DynamicLengthPacketHandler {

    private byte[] buffer = new byte[0];

    public static final int HEADER_LENGTH = 8;

    private static final int MAGIC_NUMBER = 0x12345678;
    private static final byte MAGIC_BYTE_1 = (byte) 0x12;
    private static final byte MAGIC_BYTE_2 = (byte) 0x34;
    private static final byte MAGIC_BYTE_3 = (byte) 0x56;
    private static final byte MAGIC_BYTE_4 = (byte) 0x78;

    private int bodyLength;
    private static final int MAX_BODY_LENGTH = 20 * 1024 * 1024;
    private static final int MIN_BODY_LENGTH = 0;

    private int parseFlag = PARSE_FLAG_HEADER;
    private static final int PARSE_FLAG_HEADER = 0;
    private static final int PARSE_FLAG_BODY = 1;

    public List<byte[]> handleData(byte[] data) {
        byte[] newBuffer = new byte[buffer.length + data.length];
        System.arraycopy(buffer, 0, newBuffer, 0, buffer.length);
        System.arraycopy(data, 0, newBuffer, buffer.length, data.length);
        buffer = newBuffer;

        List<byte[]> completeResults = new ArrayList<>();
        int position = 0;

        while (true) {
            if (parseFlag == PARSE_FLAG_HEADER) {

                // 处理消息头

                if (buffer.length - position < HEADER_LENGTH) {
                    break;
                }

                int magic = Byte.toUnsignedInt(buffer[position + 3]) |
                        (Byte.toUnsignedInt(buffer[position + 2]) << 8) |
                        (Byte.toUnsignedInt(buffer[position + 1]) << 16) |
                        (Byte.toUnsignedInt(buffer[position]) << 24);
                if (magic != MAGIC_NUMBER) {
                    position++;
                    continue;
                }
                bodyLength = Byte.toUnsignedInt(buffer[position + 7]) |
                        (Byte.toUnsignedInt(buffer[position + 6]) << 8) |
                        (Byte.toUnsignedInt(buffer[position + 5]) << 16) |
                        (Byte.toUnsignedInt(buffer[position + 4]) << 24);
                if (bodyLength < MIN_BODY_LENGTH || bodyLength > MAX_BODY_LENGTH) {
                    position++;
                    continue;
                }

                position += HEADER_LENGTH;
                parseFlag = PARSE_FLAG_BODY;
            }

            // 处理消息体

            if (position + bodyLength > buffer.length) {
                break;
            }

            byte[] completeResult = new byte[bodyLength];
            System.arraycopy(buffer, position, completeResult, 0, bodyLength);
            completeResults.add(completeResult);

            position += bodyLength;
            parseFlag = PARSE_FLAG_HEADER;
        }

        if (position > 0) {
            byte[] remaining = new byte[buffer.length - position];
            System.arraycopy(buffer, position, remaining, 0, remaining.length);
            buffer = remaining;
        }

        return completeResults;
    }

    public void clear() {
        buffer = new byte[0];
        parseFlag = PARSE_FLAG_HEADER;
    }

    public static byte[] buildPacket(String data) {
        byte[] body = data.getBytes();
        byte[] packet = new byte[HEADER_LENGTH + body.length];

        // 设置魔数
        packet[0] = MAGIC_BYTE_1;
        packet[1] = MAGIC_BYTE_2;
        packet[2] = MAGIC_BYTE_3;
        packet[3] = MAGIC_BYTE_4;

        // 设置消息头
        packet[4] = (byte) ((body.length >> 24) & 0xFF);
        packet[5] = (byte) ((body.length >> 16) & 0xFF);
        packet[6] = (byte) ((body.length >> 8) & 0xFF);
        packet[7] = (byte) (body.length & 0xFF);

        // 设置消息体
        System.arraycopy(body, 0, packet, HEADER_LENGTH, body.length);

        return packet;
    }
}