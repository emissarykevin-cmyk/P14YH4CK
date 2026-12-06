package jp.example.playgramauto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** ひらがな/カタカナ → ローマ字（IME入力で通る形） */
public class Romaji {

    static final Map<String, String> MAP = new HashMap<>();

    static {
        String base =
            "あa いi うu えe おo かka きki くku けke こko さsa しsi すsu せse そso " +
            "たta ちti つtu てte とto なna にni ぬnu ねne のno はha ひhi ふhu へhe ほho " +
            "まma みmi むmu めme もmo やya ゆyu よyo らra りri るru れre ろro わwa をwo " +
            "がga ぎgi ぐgu げge ごgo ざza じzi ずzu ぜze ぞzo だda ぢdi づdu でde どdo " +
            "ばba びbi ぶbu べbe ぼbo ぱpa ぴpi ぷpu ぺpe ぽpo ゔvu " +
            "ぁla ぃli ぅlu ぇle ぉlo ゃlya ゅlyu ょlyo ゎlwa " +
            "、, 。. 「[ 」] ・/ ？? ！! ー- 〜~ ，, ．.";
        for (String t : base.split(" ")) {
            if (t.length() >= 2) MAP.put(t.substring(0, 1), t.substring(1));
        }
        String two =
            "ふぁ=fa ふぃ=fi ふぇ=fe ふぉ=fo てぃ=thi でぃ=dhi うぃ=wi うぇ=we " +
            "ゔぁ=va ゔぃ=vi ゔぇ=ve ゔぉ=vo しぇ=sye じぇ=zye ちぇ=tye";
        for (String t : two.split(" ")) {
            String[] kv = t.split("=");
            MAP.put(kv[0], kv[1]);
        }
    }

    static boolean isVowel(char c) { return "aiueo".indexOf(c) >= 0; }

    public static String convert(String src) {
        // カタカナ → ひらがな、全角スペース等の整理
        StringBuilder n = new StringBuilder();
        for (char c : src.toCharArray()) {
            if (c >= 0x30A1 && c <= 0x30F6) c = (char) (c - 0x60);
            if (c == '　') c = ' ';
            n.append(c);
        }
        String s = n.toString();

        List<String> toks = new ArrayList<>();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == 'っ') { toks.add("#"); continue; }
            if (c == 'ん') { toks.add("%"); continue; }

            if (i + 1 < s.length()) {
                String two = s.substring(i, i + 2);
                if (MAP.containsKey(two)) { toks.add(MAP.get(two)); i++; continue; }
                char nx = s.charAt(i + 1);
                int yi = "ゃゅょ".indexOf(nx);
                if (yi >= 0 && "きぎしじちぢにひびぴみり".indexOf(c) >= 0) {
                    String b = MAP.get(String.valueOf(c));
                    toks.add(b.substring(0, b.length() - 1) + "y" + "auo".charAt(yi));
                    i++;
                    continue;
                }
            }
            String one = MAP.get(String.valueOf(c));
            if (one != null) toks.add(one);
            else if (c < 128) toks.add(String.valueOf(c));
            // それ以外（未変換の漢字など）は無視
        }

        StringBuilder out = new StringBuilder();
        for (int k = 0; k < toks.size(); k++) {
            String t = toks.get(k);
            String next = k + 1 < toks.size() ? toks.get(k + 1) : null;
            if (t.equals("#")) {
                if (next != null && !next.equals("#") && !next.equals("%")
                        && !isVowel(next.charAt(0)) && Character.isLetter(next.charAt(0))) {
                    out.append(next.charAt(0));
                } else {
                    out.append("xtu");
                }
            } else if (t.equals("%")) {
                if (next == null || next.equals("%") && false
                        || (!next.equals("#") && !next.equals("%")
                            && (isVowel(next.charAt(0)) || next.charAt(0) == 'y' || next.charAt(0) == 'n'))) {
                    out.append("nn");
                } else {
                    out.append("n");
                }
            } else {
                out.append(t);
            }
        }
        return out.toString();
    }
}
