/*
 * Copyright (c) 2019-2022 GeyserMC. http://geysermc.org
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

package org.geysermc.geyser.network;

/**
 * Port resolution shared by the core and the platform code that needs a port before Geyser starts,
 * so that both always arrive at the same answer.
 */
public final class BedrockPorts {

    private BedrockPorts() {
    }

    /**
     * The UDP port given by the host: {@code -DgeyserUdpPort}, else {@code GEYSER_UDP_PORT},
     * else {@code -DpluginUdpPort}. Empty when none is set.
     */
    public static String hostUdpPort() {
        return firstSet(System.getProperty("geyserUdpPort"), System.getenv("GEYSER_UDP_PORT"),
            System.getProperty("pluginUdpPort"));
    }

    /** The port from a system property such as {@code geyserSignalingPort}, else from its environment variable. */
    public static String override(String property) {
        String env = property.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase(java.util.Locale.ROOT);
        return firstSet(System.getProperty(property), System.getenv(env));
    }

    /**
     * The Bedrock port on a platform with a Java server: the host's port wins, then "clone-remote-port",
     * then the config.
     */
    public static int bedrockPort(String hostPort, int configured, boolean cloneRemotePort, int javaPort) {
        if ("server".equals(hostPort)) {
            return javaPort != -1 ? javaPort : configured;
        }
        int port = parse(hostPort);
        if (port != 0) {
            return port;
        }
        return cloneRemotePort && javaPort != -1 ? javaPort : configured;
    }

    /** The built-in signaling port: override, then config, then the Bedrock port. */
    public static int signalingPort(String override, int configured, int bedrockPort) {
        int port = parse(override);
        if (port != 0) {
            return port;
        }
        return configured != 0 ? configured : bedrockPort;
    }

    /** @return the port, or 0 if the value is not a valid port */
    public static int parse(String value) {
        try {
            int port = Integer.parseInt(value.trim());
            return port >= 1 && port <= 65535 ? port : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String firstSet(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }
}
