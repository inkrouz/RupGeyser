/*
 * Copyright (c) 2019-2026 GeyserMC. http://geysermc.org
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 * @author GeyserMC
 * @link https://github.com/GeyserMC/Geyser
 */

package org.geysermc.geyser.network.bedrock;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UdpPortMuxTest {
    private static final byte[] MAGIC = {0x00, (byte) 0xff, (byte) 0xff, 0x00, (byte) 0xfe, (byte) 0xfe, (byte) 0xfe,
        (byte) 0xfe, (byte) 0xfd, (byte) 0xfd, (byte) 0xfd, (byte) 0xfd, 0x12, 0x34, 0x56, 0x78};

    private static InetAddress publicIp() throws Exception {
        for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (!ni.isUp() || ni.isLoopback()) continue;
            for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                if (a instanceof Inet4Address && !a.isLinkLocalAddress()) return a;
            }
        }
        return null;
    }

    private static int freePort() throws Exception {
        try (DatagramSocket s = new DatagramSocket(0, InetAddress.getByName("127.0.0.1"))) {
            return s.getLocalPort();
        }
    }

    private static byte[] rakPing() {
        byte[] b = new byte[33];
        b[0] = 0x01;
        System.arraycopy(MAGIC, 0, b, 9, 16);
        return b;
    }

    private static byte[] stunRequest() {
        byte[] b = new byte[20];
        b[1] = 0x01;
        b[4] = 0x21;
        b[5] = 0x12;
        b[6] = (byte) 0xA4;
        b[7] = 0x42;
        return b;
    }

    /** Listens on one loopback address, remembers what arrives, answers with its name. */
    private static final class Backend implements AutoCloseable {
        final String name;
        final DatagramSocket socket;
        final List<byte[]> received = new CopyOnWriteArrayList<>();

        Backend(String host, int port, String name) throws Exception {
            this.name = name;
            this.socket = new DatagramSocket(new InetSocketAddress(InetAddress.getByName(host), port));
            Thread t = new Thread(() -> {
                byte[] buf = new byte[2048];
                while (!socket.isClosed()) {
                    try {
                        DatagramPacket p = new DatagramPacket(buf, buf.length);
                        socket.receive(p);
                        received.add(java.util.Arrays.copyOf(p.getData(), p.getLength()));
                        byte[] reply = name.getBytes();
                        socket.send(new DatagramPacket(reply, reply.length, p.getSocketAddress()));
                    } catch (Exception ignored) {
                        // closed
                    }
                }
            }, "backend-" + name);
            t.setDaemon(true);
            t.start();
        }

        @Override
        public void close() {
            socket.close();
        }
    }

    private static String exchange(DatagramSocket client, InetAddress ip, int port, byte[] data) throws Exception {
        client.send(new DatagramPacket(data, data.length, ip, port));
        DatagramPacket reply = new DatagramPacket(new byte[256], 256);
        client.receive(reply);
        assertEquals(ip, reply.getAddress(), "replies must come from the address the client sent to");
        assertEquals(port, reply.getPort(), "replies must come from the port the client sent to");
        return new String(reply.getData(), 0, reply.getLength());
    }

    @Test
    void routesRakNetAndWebRtcToTheirOwnBackend() throws Exception {
        InetAddress ip = publicIp();
        Assumptions.assumeTrue(ip != null, "no non-loopback IPv4 address");
        int port = freePort();
        try (Backend rak = new Backend("127.0.0.1", port, "RAK"); Backend ice = new Backend("127.0.0.2", port, "ICE")) {
            UdpPortMux mux = new UdpPortMux(port);
            mux.bind(ip.getHostAddress());
            try (DatagramSocket client = new DatagramSocket()) {
                client.setSoTimeout(2000);
                assertEquals("RAK", exchange(client, ip, port, rakPing()));
                assertEquals("ICE", exchange(client, ip, port, stunRequest()));
                // with a session, packets that could never open one are carried too
                assertEquals("RAK", exchange(client, ip, port, new byte[]{(byte) 0x84, 1, 2, 3}));
                assertEquals("ICE", exchange(client, ip, port, new byte[]{0x17, (byte) 0xfe, (byte) 0xfd, 1, 2}));
            } finally {
                mux.close();
            }
        }
    }

    @Test
    void dropsPacketsThatCannotOpenAConnection() throws Exception {
        InetAddress ip = publicIp();
        Assumptions.assumeTrue(ip != null, "no non-loopback IPv4 address");
        int port = freePort();
        try (Backend rak = new Backend("127.0.0.1", port, "RAK"); Backend ice = new Backend("127.0.0.2", port, "ICE")) {
            UdpPortMux mux = new UdpPortMux(port);
            mux.bind(ip.getHostAddress());
            try (DatagramSocket client = new DatagramSocket()) {
                client.setSoTimeout(400);
                byte[] badMagic = rakPing();
                badMagic[12] = 0x55;
                byte[][] junk = {
                    {0x42, 1, 2, 3},
                    {(byte) 0x84, 1, 2, 3},
                    {0x17, (byte) 0xfe, (byte) 0xfd, 1, 2},
                    badMagic,
                    new byte[]{0x01, 0x01, 0, 0, 0x21, 0x12, (byte) 0xA4, 0x42, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // STUN response, not a request
                };
                for (byte[] packet : junk) {
                    client.send(new DatagramPacket(packet, packet.length, ip, port));
                }
                try {
                    client.receive(new DatagramPacket(new byte[64], 64));
                    throw new AssertionError("nothing should be answered");
                } catch (SocketTimeoutException expected) {
                    // good
                }
                assertEquals(0, rak.received.size());
                assertEquals(0, ice.received.size());
            } finally {
                mux.close();
            }
        }
    }

    @Test
    void limitsHowFastOneAddressMayOpenConnections() throws Exception {
        InetAddress ip = publicIp();
        Assumptions.assumeTrue(ip != null, "no non-loopback IPv4 address");
        int port = freePort();
        try (Backend rak = new Backend("127.0.0.1", port, "RAK"); Backend ice = new Backend("127.0.0.2", port, "ICE")) {
            UdpPortMux mux = new UdpPortMux(port);
            mux.bind(ip.getHostAddress());
            List<DatagramSocket> clients = new ArrayList<>();
            try {
                for (int i = 0; i < 120; i++) {
                    DatagramSocket client = new DatagramSocket();
                    clients.add(client);
                    byte[] ping = rakPing();
                    client.send(new DatagramPacket(ping, ping.length, ip, port));
                }
                Thread.sleep(1200);
                int got = rak.received.size();
                assertTrue(got >= 1, "some connections must get through");
                assertTrue(got <= UdpPortMux.SESSION_BURST + 5, "a flood of new connections from one address must be cut, got " + got);
            } finally {
                clients.forEach(DatagramSocket::close);
                mux.close();
            }
        }
    }
}
