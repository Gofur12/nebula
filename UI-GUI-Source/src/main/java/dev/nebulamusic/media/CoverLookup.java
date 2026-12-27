package dev.nebulamusicmusic.media;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.nebulamusicmusic.util.Http;
import java.util.Locale;

/** Cover cadangan dari katalog iTunes, dipakai kalau media player tidak mengirim gambar. */
final class CoverLookup {
   private CoverLookup() {
   }

   static byte[] find(String title, String artist) {
      try {
         String cleanArtist = clean(artist);
         String cleanTitle = clean(title);
         int dash = cleanTitle.indexOf(" - ");
         if (dash > 0 && key(cleanTitle.substring(0, dash)).equals(key(cleanArtist))) {
            cleanTitle = cleanTitle.substring(dash + 3).trim();
         }
         if (cleanTitle.length() < 2) {
            return null;
         }

         for (String country : new String[]{"US", "JP"}) {
            String url = "https://itunes.apple.com/search?media=music&entity=song&limit=10&country=" + country
               + "&term=" + Http.enc(cleanTitle + " " + cleanArtist);
            Http.Response response = Http.get(url, null);
            if (response.code() != 200) {
               continue;
            }

            byte[] art = match(response.body(), key(cleanTitle), key(cleanArtist));
            if (art != null) {
               return art;
            }
         }
      } catch (Exception ignored) {
      }

      return null;
   }

   private static byte[] match(String body, String wantTitle, String wantArtist) throws Exception {
      for (JsonElement element : JsonParser.parseString(body).getAsJsonObject().getAsJsonArray("results")) {
         JsonObject song = element.getAsJsonObject();
         if (!song.has("trackName") || !song.has("artistName") || !song.has("artworkUrl100")) {
            continue;
         }

         String gotTitle = key(clean(song.get("trackName").getAsString()));
         String gotArtist = key(song.get("artistName").getAsString());
         // Ketat: lebih baik tanpa cover daripada cover lagu lain.
         boolean titleMatch = !gotTitle.isEmpty() && (gotTitle.equals(wantTitle) || wantTitle.endsWith(gotTitle));
         boolean artistMatch = !gotArtist.isEmpty() && !wantArtist.isEmpty()
            && (wantArtist.contains(gotArtist) || gotArtist.contains(wantArtist) || wantTitle.contains(gotArtist));
         if (titleMatch && artistMatch) {
            return Http.getBytes(song.get("artworkUrl100").getAsString().replace("100x100", "300x300"));
         }
      }

      return null;
   }

   private static String clean(String text) {
      if (text == null) {
         return "";
      }

      return text.replaceAll("(?i)\\s(feat|ft)\\.?\\s.*$", "")
         .replaceAll("[\\(\\[【「『][^\\)\\]】」』]*[\\)\\]】」』]", " ")
         .replaceAll("(?i)\\b(official|music video|video|audio|lyrics?|mv|topic)\\b", " ")
         .replaceAll("\\s+", " ")
         .trim();
   }

   private static String key(String text) {
      return text.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
   }
}
