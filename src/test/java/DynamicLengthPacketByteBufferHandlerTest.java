import com.my.handler.DynamicLengthPacketByteBufferHandler;
import org.junit.Test;

import java.util.List;

public class DynamicLengthPacketByteBufferHandlerTest {

    // 1. 单个完整数据包
    @Test
    public void test1_1() {
        byte[] packet = DynamicLengthPacketByteBufferHandler.buildPacket("Hello");

        DynamicLengthPacketByteBufferHandler handler = new DynamicLengthPacketByteBufferHandler();

        List<byte[]> results = handler.handleData(packet);

        System.out.println("解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }
    }

    // 2. 多个完整数据包（粘包）
    @Test
    public void test1_2() {
        byte[] packet1 = DynamicLengthPacketByteBufferHandler.buildPacket("Hello");
        byte[] packet2 = DynamicLengthPacketByteBufferHandler.buildPacket("World");
        byte[] packet3 = DynamicLengthPacketByteBufferHandler.buildPacket("Java");

        byte[] combined = new byte[packet1.length + packet2.length + packet3.length];
        System.arraycopy(packet1, 0, combined, 0, packet1.length);
        System.arraycopy(packet2, 0, combined, packet1.length, packet2.length);
        System.arraycopy(packet3, 0, combined, packet1.length + packet2.length, packet3.length);

        DynamicLengthPacketByteBufferHandler handler = new DynamicLengthPacketByteBufferHandler();

        List<byte[]> results = handler.handleData(combined);

        System.out.println("解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }

        results = handler.handleData(combined);

        System.out.println("解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }
    }

    // 3. 不完整数据包（半包）
    @Test
    public void test1_3() {
        byte[] fullPacket = DynamicLengthPacketByteBufferHandler.buildPacket("HelloWorld");
        byte[] partialData = new byte[8];
        System.arraycopy(fullPacket, 0, partialData, 0, 8);

        DynamicLengthPacketByteBufferHandler handler = new DynamicLengthPacketByteBufferHandler();

        List<byte[]> results = handler.handleData(partialData);

        System.out.println("解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }
    }

    // 4. 分包处理
    @Test
    public void test1_4() {
        byte[] fullPacket = DynamicLengthPacketByteBufferHandler.buildPacket("HelloWorldJava");

        byte[] part1 = new byte[6]; // 头部 + 2 字节身体
        byte[] part2 = new byte[5]; // 5 字节身体
        byte[] part3 = new byte[7]; // 7 字节身体
        System.arraycopy(fullPacket, 0, part1, 0, 6);
        System.arraycopy(fullPacket, 6, part2, 0, 5);
        System.arraycopy(fullPacket, 11, part3, 0, 7);

        DynamicLengthPacketByteBufferHandler handler = new DynamicLengthPacketByteBufferHandler();

        List<byte[]> results = handler.handleData(part1);

        System.out.println("第 1 次解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }

        results = handler.handleData(part2);

        System.out.println("第 2 次解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }

        results = handler.handleData(part3);

        System.out.println("第 3 次解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }
    }

    // 5. 空数据包
    @Test
    public void test1_5() {
        byte[] packet = DynamicLengthPacketByteBufferHandler.buildPacket("");

        DynamicLengthPacketByteBufferHandler handler = new DynamicLengthPacketByteBufferHandler();

        List<byte[]> results = handler.handleData(packet);

        System.out.println("解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }
    }

    // 遇到错误的长度值
    @Test
    public void test2_1() {
        byte[] someData1 = DynamicLengthPacketByteBufferHandler.buildPacket("Hello");
        byte[] someData2 = DynamicLengthPacketByteBufferHandler.buildPacket("World");
        byte[] someData3 = DynamicLengthPacketByteBufferHandler.buildPacket("Java");

        someData1[0] = (byte) 0x00;
        someData1[1] = (byte) 0x00;
        someData1[2] = (byte) 0x00;
        someData1[3] = (byte) 0x07;

        DynamicLengthPacketByteBufferHandler handler = new DynamicLengthPacketByteBufferHandler();

        List<byte[]> results = handler.handleData(someData1);

        System.out.println("第 1 次解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }

        results = handler.handleData(someData2);

        System.out.println("第 2 次解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }

        results = handler.handleData(someData3);

        System.out.println("第 3 次解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }
    }

    // 遇到过长的长度值
    @Test
    public void test2_2() {
        byte[] someData1 = DynamicLengthPacketByteBufferHandler.buildPacket("Hello");
        byte[] someData2 = DynamicLengthPacketByteBufferHandler.buildPacket("World");
        byte[] someData3 = DynamicLengthPacketByteBufferHandler.buildPacket("Java");

        someData1[0] = (byte) 0x0F;
        someData1[1] = (byte) 0xFF;
        someData1[2] = (byte) 0xFF;
        someData1[3] = (byte) 0xFF;

        DynamicLengthPacketByteBufferHandler handler = new DynamicLengthPacketByteBufferHandler();

        List<byte[]> results = handler.handleData(someData1);

        System.out.println("第 1 次解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }

        results = handler.handleData(someData2);

        System.out.println("第 2 次解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }

        results = handler.handleData(someData3);

        System.out.println("第 3 次解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }
    }

    // 遇到过长的长度值
    @Test
    public void test2_3() {
        byte[] someData1 = DynamicLengthPacketByteBufferHandler.buildPacket("Hello");
        byte[] someData2 = DynamicLengthPacketByteBufferHandler.buildPacket("World");
        byte[] someData3 = DynamicLengthPacketByteBufferHandler.buildPacket("Java");

        someData1[0] = (byte) 0xFF;
        someData1[1] = (byte) 0xFF;
        someData1[2] = (byte) 0xFF;
        someData1[3] = (byte) 0xFF;

        DynamicLengthPacketByteBufferHandler handler = new DynamicLengthPacketByteBufferHandler();

        List<byte[]> results = handler.handleData(someData1);

        System.out.println("第 1 次解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }

        results = handler.handleData(someData2);

        System.out.println("第 2 次解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }

        results = handler.handleData(someData3);

        System.out.println("第 3 次解析结果数量: " + results.size());
        for (byte[] result : results) {
            System.out.println("解析内容: " + new String(result));
        }
    }
}