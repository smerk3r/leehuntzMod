package ru.ilyastroymods;

import net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.network.ClientSession;
import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.event.session.DisconnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.factory.ClientNetworkSessionFactory;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundLoginPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundChatCommandPacket;

import java.net.InetSocketAddress;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class BotManager {
    public static final int MAX_BOTS = 3;
    private static final long CONNECTION_INTERVAL_SECONDS = 5L;
    private static final long AUTH_TIMEOUT_SECONDS = 30L;

    private static final ScheduledExecutorService CONNECTOR =
            Executors.newSingleThreadScheduledExecutor(task -> {
                Thread thread = new Thread(task, "ilyastroymods-bot-connector");
                thread.setDaemon(true);
                return thread;
            });
    private static final List<BotInstance> BOTS = new CopyOnWriteArrayList<>();
    private static volatile String lastMessage = "Боты не запущены.";

    private BotManager() {
    }

    public static synchronized String start(String address, String baseName, int amount,
                                            String loginPassword,
                                            boolean administratorPermissionConfirmed) {
        if (!administratorPermissionConfirmed) {
            return lastMessage = "Сначала подтверди разрешение администратора сервера.";
        }
        if (!BOTS.isEmpty()) {
            return lastMessage = "Сначала останови текущих ботов.";
        }
        if (loginPassword == null || loginPassword.isBlank()) {
            return lastMessage = "Введи пароль заранее созданной администратором учётной записи.";
        }

        ServerAddress parsed;
        try {
            parsed = ServerAddress.parse(address);
        } catch (IllegalArgumentException exception) {
            return lastMessage = exception.getMessage();
        }

        String prefix = ModConfig.sanitizeName(baseName);
        int safeCount = Math.max(1, Math.min(MAX_BOTS, amount));
        String target = parsed.host() + ":" + parsed.port();

        for (int index = 1; index <= safeCount; index++) {
            String nickname = prefix + "_" + index;
            if (nickname.length() > 16) {
                return lastMessage = "Ник слишком длинный. Укороти базовое имя до 12 символов.";
            }
            BotInstance bot = new BotInstance(nickname, target, loginPassword.toCharArray());
            BOTS.add(bot);
            int delay = index - 1;
            CONNECTOR.schedule(() -> connect(bot, parsed), delay * CONNECTION_INTERVAL_SECONDS,
                    TimeUnit.SECONDS);
        }

        return lastMessage = "Подключение запущено: " + safeCount + " подготовленных аккаунтов к "
                + target + ". Интервал между входами — 5 секунд.";
    }

    public static synchronized void stopAll() {
        for (BotInstance bot : BOTS) {
            bot.status = "Отключение…";
            clearPassword(bot);
            ClientSession session = bot.session;
            if (session != null) {
                try {
                    session.disconnect(Component.text("Stopped by user"));
                } catch (Exception ignored) {
                    // The connection may already be closed.
                }
            } else {
                bot.status = "Остановлен";
            }
        }
        BOTS.clear();
        lastMessage = "Все подключения остановлены.";
    }

    public static String getLastMessage() {
        return lastMessage;
    }

    public static List<String> getStatusLines() {
        if (BOTS.isEmpty()) {
            return List.of("Нет активных ботов.");
        }
        return BOTS.stream()
                .limit(MAX_BOTS)
                .map(bot -> bot.name + " — " + bot.status)
                .toList();
    }

    private static void connect(BotInstance bot, ServerAddress address) {
        if (!BOTS.contains(bot)) {
            return;
        }

        try {
            bot.status = "Подключается…";
            // Offline-name handshake is only allowed to continue after the server's own
            // password challenge has been answered with an administrator-issued credential.
            MinecraftProtocol protocol = new MinecraftProtocol(bot.name);
            ClientSession session = ClientNetworkSessionFactory.factory()
                    .setRemoteSocketAddress(new InetSocketAddress(address.host(), address.port()))
                    .setProtocol(protocol)
                    .create();
            bot.session = session;

            session.addListener(new SessionAdapter() {
                @Override
                public void packetReceived(Session currentSession, Packet packet) {
                    if (packet instanceof ClientboundLoginPacket) {
                        bot.status = "Ожидает серверную авторизацию";
                        if (bot.authTimeoutScheduled.compareAndSet(false, true)) {
                            CONNECTOR.schedule(() -> {
                                if (BOTS.contains(bot) && !bot.authenticated
                                        && bot.session != null && bot.session.isConnected()) {
                                    bot.status = "Нет подтверждения пароля — отключён";
                                    lastMessage = bot.name + ": сервер не подтвердил авторизацию, отключаю.";
                                    bot.session.disconnect(Component.text("Authentication was not confirmed"));
                                    clearPassword(bot);
                                }
                            }, AUTH_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                        }
                        return;
                    }

                    if (packet instanceof ClientboundSystemChatPacket chat) {
                        handleServerMessage(bot, currentSession,
                                chat.getContent().toString().toLowerCase(Locale.ROOT));
                    }
                }

                @Override
                public void disconnected(DisconnectedEvent event) {
                    if (!bot.authenticated) {
                        bot.status = "Отключён до авторизации";
                    } else {
                        bot.status = "Отключён";
                    }
                    clearPassword(bot);
                    lastMessage = bot.name + " отключён: " + safeReason(event);
                }
            });

            session.connect();
        } catch (Exception exception) {
            bot.status = "Ошибка подключения";
            clearPassword(bot);
            lastMessage = bot.name + ": " + safeError(exception);
        }
    }

    private static void handleServerMessage(BotInstance bot, Session session, String message) {
        if (!session.isConnected()) {
            return;
        }

        boolean asksToRegister = message.contains("/register")
                || message.contains("please register")
                || message.contains("register to")
                || message.contains("зарегистрируйтесь")
                || message.contains("зарегистрируйся")
                || message.contains("регистрация");

        if (asksToRegister) {
            bot.status = "Нужна предварительная регистрация администратором";
            lastMessage = bot.name + ": попроси администратора заранее создать этот аккаунт.";
            session.disconnect(Component.text("Bot account must be provisioned by the server administrator"));
            clearPassword(bot);
            return;
        }

        boolean asksToLogin = message.contains("/login")
                || message.contains("please login")
                || message.contains("please log in")
                || message.contains("войдите")
                || message.contains("авторизуйтесь");

        if (asksToLogin && bot.loginCommandSent.compareAndSet(false, true)) {
            String password = new String(bot.password);
            session.send(new ServerboundChatCommandPacket("login " + password));
            bot.status = "Отправлена команда входа";
            lastMessage = bot.name + ": отправлена команда входа в заранее созданный аккаунт.";
            clearPassword(bot);
            return;
        }

        boolean loginSucceeded = message.contains("successfully logged in")
                || message.contains("you are now logged in")
                || message.contains("login successful")
                || message.contains("успешно авториз")
                || message.contains("успешно вош")
                || message.contains("вход выполнен")
                || message.contains("авторизация успеш");
        if (loginSucceeded) {
            bot.authenticated = true;
            bot.status = "Авторизован — ожидание игрового AI";
            lastMessage = bot.name + ": сервер подтвердил авторизацию.";
            clearPassword(bot);
        }
    }

    private static void clearPassword(BotInstance bot) {
        if (bot.password != null) {
            Arrays.fill(bot.password, '\0');
            bot.password = null;
        }
    }

    private static String safeReason(DisconnectedEvent event) {
        try {
            return String.valueOf(event.getReason());
        } catch (Exception ignored) {
            return "соединение закрыто";
        }
    }

    private static String safeError(Exception exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            return exception.getClass().getSimpleName();
        }
        return message.length() > 100 ? message.substring(0, 100) : message;
    }

    private record ServerAddress(String host, int port) {
        private static ServerAddress parse(String input) {
            if (input == null || input.isBlank()) {
                throw new IllegalArgumentException("Укажи IP или домен сервера.");
            }

            String value = input.trim();
            if (value.contains("/") || value.contains("\\") || value.contains(" ")) {
                throw new IllegalArgumentException("Адрес сервера указан неверно.");
            }

            String host = value;
            int port = 25565;
            if (value.startsWith("[")) {
                int closing = value.indexOf(']');
                if (closing < 0) {
                    throw new IllegalArgumentException("Проверь IPv6-адрес в квадратных скобках.");
                }
                host = value.substring(1, closing);
                if (closing + 1 < value.length()) {
                    if (value.charAt(closing + 1) != ':') {
                        throw new IllegalArgumentException("Неверный формат порта.");
                    }
                    port = parsePort(value.substring(closing + 2));
                }
            } else {
                int colon = value.lastIndexOf(':');
                if (colon > 0 && value.indexOf(':') == colon) {
                    host = value.substring(0, colon);
                    port = parsePort(value.substring(colon + 1));
                }
            }

            if (host.isBlank() || host.length() > 253) {
                throw new IllegalArgumentException("Проверь адрес сервера.");
            }
            return new ServerAddress(host, port);
        }

        private static int parsePort(String text) {
            try {
                int value = Integer.parseInt(text);
                if (value < 1 || value > 65535) {
                    throw new IllegalArgumentException("Порт должен быть от 1 до 65535.");
                }
                return value;
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Порт указан неверно.");
            }
        }
    }

    private static final class BotInstance {
        private final String name;
        private final String server;
        private final AtomicBoolean loginCommandSent = new AtomicBoolean();
        private final AtomicBoolean authTimeoutScheduled = new AtomicBoolean();
        private volatile String status = "В очереди…";
        private volatile ClientSession session;
        private volatile char[] password;
        private volatile boolean authenticated;

        private BotInstance(String name, String server, char[] password) {
            this.name = name;
            this.server = server;
            this.password = password;
        }
    }
}
