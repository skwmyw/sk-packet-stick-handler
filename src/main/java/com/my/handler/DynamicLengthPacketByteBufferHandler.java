package com.my.handler;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * 粘包处理器（基于消息头 + 消息体 + ByteBuffer 实现）
 */
public class DynamicLengthPacketByteBufferHandler {

    private ByteBuffer buffer = ByteBuffer.allocate(0);

    public static final int HEADER_LENGTH = 8;

    private static final int MAGIC_NUMBER = 0x12345678;

    private int bodyLength;
    private static final int MAX_BODY_LENGTH = 20 * 1024 * 1024;
    private static final int MIN_BODY_LENGTH = 0;

    private int parseFlag = PARSE_FLAG_HEADER;
    private static final int PARSE_FLAG_HEADER = 0;
    private static final int PARSE_FLAG_BODY = 1;

    public List<byte[]> handleData(byte[] data) {
        ByteBuffer newBuffer = ByteBuffer.allocate(buffer.remaining() + data.length);
        newBuffer.put(buffer);
        newBuffer.put(data);
        newBuffer.flip(); // 切换到读模式
        buffer = newBuffer;

        List<byte[]> completeResults = new ArrayList<>();

        while (buffer.remaining() > 0) {
            if (parseFlag == PARSE_FLAG_HEADER) {

                // 处理消息头

                if (buffer.remaining() < HEADER_LENGTH) {
                    break;
                }

                buffer.mark();

                int magic = buffer.getInt();
                if (magic != MAGIC_NUMBER) {
                    buffer.reset();
                    buffer.get();
                    continue;
                }
                bodyLength = buffer.getInt();
                if (bodyLength < MIN_BODY_LENGTH || bodyLength > MAX_BODY_LENGTH) {
                    buffer.reset();
                    buffer.get();
                    continue;
                }

                parseFlag = PARSE_FLAG_BODY;
            }

            // 处理消息体

            if (buffer.remaining() < bodyLength) {

                // 回退位置，消息头已经读取，但是消息体不完整
                buffer.reset();
                parseFlag = PARSE_FLAG_HEADER;
                break;
            }

            byte[] completeResult = new byte[bodyLength];
            buffer.get(completeResult);
            completeResults.add(completeResult);
            parseFlag = PARSE_FLAG_HEADER;
        }

        // 保存剩余数据
        if (buffer.remaining() > 0) {
            ByteBuffer remaining = ByteBuffer.allocate(buffer.remaining());
            remaining.put(buffer);
            remaining.flip();
            buffer = remaining;
        }

        return completeResults;
    }

    public void clear() {
        buffer = ByteBuffer.allocate(0);
        parseFlag = PARSE_FLAG_HEADER;
    }

    public static byte[] buildPacket(String data) {
        byte[] body = data.getBytes();
        ByteBuffer packet = ByteBuffer.allocate(HEADER_LENGTH + body.length);

        // 设置魔数
        packet.putInt(MAGIC_NUMBER);

        // 设置消息头
        packet.putInt(body.length);

        // 设置消息体
        packet.put(body);

        return packet.array();
    }
}