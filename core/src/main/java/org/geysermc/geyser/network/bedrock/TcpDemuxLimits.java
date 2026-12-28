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

import java.net.InetAddress;
import java.util.HashMap;
import java.util.Map;

/**
 * Admission limits for connections relayed to the built-in signaling: a cap on parallel connections per address
 * (slow-loris), a cap overall, and a token bucket for new connections per address.
 */
public final class TcpDemuxLimits {
    private final int maxPerIp;
    private final int maxGlobal;
    private final int burst;
    private final double refillPerSecond;

    private final Map<InetAddress, Entry> entries = new HashMap<>();
    private int global;

    private static final class Entry {
        int active;
        double tokens;
        long last;

        Entry(double tokens, long last) {
            this.tokens = tokens;
            this.last = last;
        }
    }

    public TcpDemuxLimits() {
        this(64, 2048, 120, 20.0); // many players may share one address (NAT, hosting proxy)
    }

    public TcpDemuxLimits(int maxPerIp, int maxGlobal, int burst, double refillPerSecond) {
        this.maxPerIp = maxPerIp;
        this.maxGlobal = maxGlobal;
        this.burst = burst;
        this.refillPerSecond = refillPerSecond;
    }

    public synchronized boolean acquire(InetAddress ip) {
        long now = System.nanoTime();
        if (entries.size() > 20000) {
            entries.values().removeIf(e -> e.active == 0 && now - e.last > 60_000_000_000L);
        }
        Entry e = entries.computeIfAbsent(ip, k -> new Entry(burst, now));
        e.tokens = Math.min(burst, e.tokens + (now - e.last) / 1e9 * refillPerSecond);
        e.last = now;
        if (e.tokens < 1 || e.active >= maxPerIp || global >= maxGlobal) {
            return false;
        }
        e.tokens -= 1;
        e.active++;
        global++;
        return true;
    }

    public synchronized void release(InetAddress ip) {
        Entry e = entries.get(ip);
        if (e != null && e.active > 0) {
            e.active--;
            global--;
        }
    }
}
