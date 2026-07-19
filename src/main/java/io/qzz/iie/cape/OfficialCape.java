package io.qzz.iie.cape;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Official Minecraft cape textures hosted on Minecraft's texture CDN. */
public record OfficialCape(String id, String displayName, String textureUrl) {
    private static final Map<String, OfficialCape> CAPES = new LinkedHashMap<>();

    static {
        register("15th_anniversary", "15th Anniversary", "cd9d82ab17fd92022dbd4a86cde4c382a7540e117fae7b9a2853658505a80625");
        register("vanilla", "Vanilla", "f9a76537647989f9a0b6d001e320dac591c359e9e61a31f4ce11c88f207f0ad4");
        register("migrator", "Migrator", "2340c0e03dd24a11b15a8b33c2a7e9e32abb2051b2481d0ba7defd635ca7a933");
        register("purple_heart", "Purple Heart", "cb40a92e32b57fd732a00fc325e7afb00a7ca74936ad50d8e860152e482cfbde");
        register("follower", "Follower's", "569b7f2a1d00d26f30efe3f9ab9ac817b1e6d35f4f3cfb0324ef2d328223d350");
        register("cherry_blossom", "Cherry Blossom", "afd553b39358a24edfe3b8a9a939fa5fa4faa4d9a9c3d6af8eafb377fa05c2bb");
        register("mcc_15th_year", "MCC 15th Year", "56c35628fe1c4d59dd52561a3d03bfa4e1a76d397c8b9c476c2f77cb6aebb1df");
        register("mojang_office", "Mojang Office", "5c29410057e32abec02d870ecb52ec25fb45ea81e785a7854ae8429d7236ca26");
        register("minecraft_experience", "Minecraft Experience", "7658c5025c77cfac7574aab3af94a46a8886e3b7722a895255fbf22ab8652434");
        register("menace", "Menace", "b1fc59bc3de3cda3ed4d99c3d65b721c57cec900ece350cbda6f451099e078e7");
        register("home", "Home", "4b5de481e1b41f51c678155ff965c7e9526c7c641aaaf97a501916c7cb101c4b");
        register("yearn", "Yearn", "308b32a9e303155a0b4262f9e5483ad4a22e3412e84fe8385a0bdd73dc41fa89");
        register("common", "Common", "5ec930cdd2629c8771655c60eebeb867b4b6559b0e6d3bc71c40c96347fa03f0");
        register("founders", "Founder's", "99aba02ef05ec6aa4d42db8ee43796d6cd50e4b2954ab29f0caeb85f96bf52a1");
        register("pan", "Pan", "28de4a81688ad18b49e735a273e086c18f1e3966956123ccb574034c06f5d336");
        register("copper", "Copper", "5e6f3193e74cd16cdd6637d9bae5484e3a37ff2a14c2d157c659a07810b1bdca");
        register("zombie_horse", "Zombie Horse", "a3f6e4f14801f3ea55e3d95b9b4ef3b5e8802d947f669de93d6ec4b9354a436b");
        register("minecon_2011", "MINECON 2011", "953cac8b779fe41383e675ee2b86071a71658f2180f56fbce8aa315ea70e2ed6");
        register("builder", "Builder", "2c579968c64c1719740fd8c2a451461879b238002574fce48f7d1a7c36a1c7d4");
        register("moonlight_trail", "Moonlight Trail", "fe8a02dfe9e390e44ff33d69feef9d3943f76d3901015bbd50f0b67722d288bd");
    }

    private static void register(String id, String displayName, String textureHash) {
        CAPES.put(id, new OfficialCape(id, displayName,
                "https://textures.minecraft.net/texture/" + textureHash));
    }

    public static Collection<String> ids() {
        return CAPES.keySet();
    }

    public static Optional<OfficialCape> byId(String id) {
        return Optional.ofNullable(CAPES.get(id));
    }
}
