package ltd.tgwgroup.ansit;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/** Credentials never enter shell arguments, process output or state queries. */
public final class RootServiceStarter {
    public enum State { RUNNING, STOPPED, UNKNOWN }
    public enum Hook { LOADED, ABSENT, UNKNOWN }
    public static final class Snapshot {
        final State state;
        final String version, apk, hookVersion, hookApk;
        final Hook hook;
        Snapshot(State state, String version, String apk, Hook hook, String hookVersion, String hookApk) {
            this.state = state; this.version = version; this.apk = apk;
            this.hook = hook; this.hookVersion = hookVersion; this.hookApk = hookApk;
        }
        boolean serviceCurrent(String expected) { return state == State.RUNNING && expected.equals(apk) && BuildConfig.VERSION_NAME.equals(version); }
        boolean hookCurrent(String expected) { return hook == Hook.LOADED && expected.equals(hookApk) && BuildConfig.VERSION_NAME.equals(hookVersion); }
    }
    private record Result(int exitCode, String output) { }
    static void start(String installedApk, File log) throws Exception {
        Result result = execute(installedApk, "bootstrap " + quote(installedApk) + " " + quote(log.getAbsolutePath()), 90);
        if (result.exitCode != 0 || !hasLine(result.output, "ANSIT_SERVICE_READY " + RootMain.SERVICE_VERSION))
            throw new IOException("Gagal memulai; izinkan akses Root untuk AnsIt lalu coba lagi");
    }
    static State state(String installedApk) throws Exception {
        Result result = execute(installedApk, "manage state", 15);
        return parseState(result.output, result.exitCode);
    }
    static Snapshot inspect(String installedApk) throws Exception {
        Result result = execute(installedApk, "manage inspect", 60);
        return parseInspection(result.output, result.exitCode);
    }
    static void restartSystemUi(String installedApk) throws Exception {
        Result result = execute(installedApk, "restart-systemui", 20);
        if (result.exitCode != 0 || !hasLine(result.output, "ANSIT_SYSTEMUI_RESTART_SENT"))
            throw new IOException("Gagal memulai ulang SystemUI; periksa izin di pengelola Root atau mulai ulang secara manual");
    }
    static void stop(String installedApk) throws Exception {
        Result result = execute(installedApk, "manage stop", 20);
        if (parseState(result.output, result.exitCode) != State.STOPPED) throw new IOException("Layanan belum terkonfirmasi berhenti, coba lagi");
    }
    static void triggerUri(String installedApk, TriggerProtocol.UriAction action) throws IOException, InterruptedException {
        Result result = execute(installedApk, "manage " + action.argument, 10);
        if (result.exitCode == 0) {
            if (hasLine(result.output, TriggerProtocol.URI_TRIGGERED)) return;
            if (hasLine(result.output, "ANSIT_SERVICE_STOPPED"))
                throw new IOException("Mulai dulu layanan menjawab di AnsIt");
            if (hasLine(result.output, TriggerProtocol.URI_NEEDS_SESSION))
                throw new IOException("Masuk ke mode menjawab berkelanjutan dulu sebelum pindah soal");
            if (hasLine(result.output, TriggerProtocol.URI_ANSWER_PENDING))
                throw new IOException("Jawaban saat ini masih dibuat, pindah soal nanti");
            if (hasLine(result.output, TriggerProtocol.UNAVAILABLE))
                throw new IOException("Buka kunci layar dan pastikan layanan menjawab AnsIt sudah siap");
        }
        throw new IOException("Tidak bisa memicu jawaban; periksa layanan dan izin Root di AnsIt");
    }
    static void refreshOverlay(String installedApk) throws Exception {
        Result result = execute(installedApk, "refresh-overlay", 20);
        if (result.exitCode != 0 || !(hasLine(result.output, "ANSIT_OVERLAY_APPLIED") || hasLine(result.output, "ANSIT_OVERLAY_SAVED")))
            throw new IOException("Pengaturan tampilan tersimpan, tetapi penyegaran jawaban saat ini belum terkonfirmasi");
    }
    static void prepareAdjustment(String installedApk) throws Exception {
        Result result = execute(installedApk, "prepare-adjustment", 20);
        if (result.exitCode != 0 || !hasLine(result.output, "ANSIT_EDITOR_READY"))
            throw new IOException("Gagal menyembunyikan jawaban saat ini; periksa layanan lalu coba lagi");
    }
    static State parseState(String output, int exitCode) throws IOException {
        boolean running = hasLine(output, "ANSIT_SERVICE_RUNNING");
        boolean stopped = hasLine(output, "ANSIT_SERVICE_STOPPED");
        if (exitCode != 0 || running == stopped) throw new IOException("Tidak bisa memastikan status layanan; periksa izin Root lalu coba lagi");
        return running ? State.RUNNING : State.STOPPED;
    }
    static Snapshot parseInspection(String output, int exitCode) throws IOException {
        State state = parseState(output, exitCode);
        if (!hasLine(output, "ANSIT_ROOT_OK")) throw new IOException("Izinkan akses Root untuk AnsIt lalu periksa ulang");
        String version = "", apk = "", hookVersion = "", hookApk = "";
        Hook hook = Hook.UNKNOWN;
        int identities = 0, hooks = 0;
        for (String line : output.split("\\R")) {
            if (line.startsWith("ANSIT_SERVICE_IDENTITY ")) {
                String[] values = line.split(" ");
                if (values.length != 3 || !values[1].matches("[A-Za-z0-9._-]+") || !values[2].matches("legacy|[a-f0-9]{64}"))
                    throw new IOException("Respons versi layanan tidak wajar, coba lagi");
                identities++; version = values[1]; apk = values[2];
            } else if (line.startsWith("ANSIT_HOOK_LOADED ")) {
                String[] values = line.split(" ");
                if (values.length != 3 || !values[1].matches("[A-Za-z0-9._-]+") || !values[2].matches("[a-f0-9]{64}"))
                    throw new IOException("Respons status modul tidak wajar, coba lagi");
                hooks++; hook = Hook.LOADED; hookVersion = values[1]; hookApk = values[2];
            } else if (line.equals("ANSIT_HOOK_ABSENT")) { hooks++; hook = Hook.ABSENT; }
            else if (line.equals("ANSIT_HOOK_UNKNOWN")) { hooks++; hook = Hook.UNKNOWN; }
        }
        if (hooks != 1 || identities != (state == State.RUNNING ? 1 : 0)) throw new IOException("Respons pemeriksaan mandiri tidak lengkap, periksa ulang");
        return new Snapshot(state, version, apk, hook, hookVersion, hookApk);
    }
    private static boolean hasLine(String output, String expected) {
        for (String line : output.split("\\R")) if (line.equals(expected)) return true;
        return false;
    }
    private static Result execute(String installedApk, String arguments, int timeout) throws IOException, InterruptedException {
        String command = "CLASSPATH=" + quote(installedApk)
            + " /system/bin/app_process /system/bin " + RootMain.class.getName() + " " + arguments;
        Process root = new ProcessBuilder("su", "-c", command).redirectErrorStream(true).start();
        StringBuilder output = new StringBuilder();
        Thread reader = new Thread(() -> {
            try (var lines = new java.io.BufferedReader(new java.io.InputStreamReader(root.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = lines.readLine()) != null) synchronized (output) {
                    if (output.length() < 8192) output.append(line).append('\n');
                }
            } catch (IOException ignored) { }
        }, "ansit-root-result");
        reader.setDaemon(true); reader.start();
        if (!root.waitFor(timeout, TimeUnit.SECONDS)) {
            root.destroy(); throw new IOException("Izin Root atau operasi layanan melewati batas waktu, coba lagi");
        }
        reader.join(2000);
        synchronized (output) { return new Result(root.exitValue(), output.toString()); }
    }
    private static String quote(String value) { return "'" + value.replace("'", "'\"'\"'") + "'"; }
}
