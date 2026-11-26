package ltd.tgwgroup.ansit;

import java.io.File;
import java.net.URI;
import org.json.JSONObject;

final class ApiConfig {
    static final String FILE_NAME = "api-config.json";
    final String address, key, model, endpoint;
    static final class Invalid extends Exception { Invalid(String message) { super(message); } }
    ApiConfig(String address, String key, String model) throws Invalid {
        this.address = address.trim(); this.key = key.trim(); this.model = model.trim();
        if (this.address.isEmpty()) throw new Invalid("Isi alamat endpoint terlebih dahulu");
        if (this.key.isEmpty() || this.key.chars().anyMatch(Character::isISOControl)) throw new Invalid("Isi API Key yang valid");
        if (this.model.isEmpty() || this.model.length() > 200 || this.model.chars().anyMatch(Character::isISOControl)) throw new Invalid("Isi nama model");
        try {
            URI uri = new URI(this.address);
            if (!("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme())) || uri.getHost() == null
                || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) throw new Exception();
            String base = this.address.replaceAll("/+$", "");
            if (base.endsWith("/chat/completions")) endpoint = base;
            else endpoint = base + (uri.getPath() == null || uri.getPath().isEmpty() || uri.getPath().equals("/") ? "/v1/chat/completions" : "/chat/completions");
        } catch (Exception e) { throw new Invalid("Alamat harus berupa alamat dasar HTTP(S) atau alamat /chat/completions lengkap, tanpa parameter kueri"); }
    }
    JSONObject json() throws Exception { return new JSONObject().put("address", address).put("key", key).put("model", model); }
    static ApiConfig read(File file) throws Exception {
        if (!file.isFile()) throw new Invalid("Simpan dulu alamat, API Key, dan nama model di AnsIt");
        JSONObject json = PrivateSettings.read(file, 16_384);
        return new ApiConfig(json.getString("address"), json.getString("key"), json.getString("model"));
    }
}
