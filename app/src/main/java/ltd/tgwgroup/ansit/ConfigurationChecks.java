package ltd.tgwgroup.ansit;

import java.io.File;
import org.json.JSONObject;

/** Real requests are checked before a caller may publish new settings. */
final class ConfigurationChecks {
    interface Probes { VisionProbe create(); }
    interface Publisher { void write(File file, JSONObject value) throws Exception; }
    private final Probes probes;
    private final String searchEndpoint;
    private final Publisher publisher;
    ConfigurationChecks() { this(VisionProbe::create, SearchConfig.ENDPOINT); }
    ConfigurationChecks(Probes probes, String searchEndpoint) { this(probes, searchEndpoint, PrivateSettings::write); }
    ConfigurationChecks(Probes probes, String searchEndpoint, Publisher publisher) {
        this.probes = probes; this.searchEndpoint = searchEndpoint; this.publisher = publisher;
    }

    String saveModel(LlmCall call, ApiConfig config, boolean tools, File target) throws Exception {
        call.limitSeconds(120);
        String result = model(call, config, tools);
        call.check();
        publisher.write(target, config.json());
        return result;
    }
    String saveSearch(LlmCall call, SearchConfig search, ApiConfig savedModel, File target) throws Exception {
        call.limitSeconds(120);
        String result = search(call, search, savedModel);
        call.check();
        publisher.write(target, search.json());
        return result;
    }

    String model(LlmCall call, ApiConfig config, boolean tools) throws Exception {
        call.verifyModel(config, probes.create(), tools);
        return tools ? "Pengujian input gambar dan pemanggilan alat berhasil" : "Pengujian input gambar berhasil";
    }
    String search(LlmCall call, SearchConfig search, ApiConfig savedModel) throws Exception {
        if (!search.enabled) return "Pencarian dinonaktifkan (tidak ada pengujian jaringan)";
        int count = new DeepSeekSearch(call, search.key, searchEndpoint).search("Dokumentasi API resmi DeepSeek", 1).getJSONArray("results").length();
        String result = count > 0 ? "Pengujian endpoint pencarian berhasil" : "Endpoint pencarian merespons normal (kueri uji belum ada hasil yang cocok)";
        if (search.enabled && savedModel != null) {
            call.verifyModel(savedModel, probes.create(), true);
            result += "; pengujian gambar dan pemanggilan alat model utama berhasil";
        } else if (search.enabled) result += "; uji dan simpan konfigurasi model dulu untuk memastikan kemampuan alatnya";
        return result;
    }
}
