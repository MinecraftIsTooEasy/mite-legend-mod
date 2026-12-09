package cn.wensc.mitemod.legend.gm;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/** 照搬 OLD GuiTokenChecker.getMachinecode 与 HttpUtil.sendPost(String,String)。 */
public final class GmAuth {
    private GmAuth() {
    }

    public static String getMachinecode() {
        String wmic = execAndRead(new String[]{"wmic", "csproduct", "get", "UUID"});
        if (wmic != null && !wmic.trim().isEmpty()) {
            return cleanUUID(wmic);
        }

        String ps = execAndRead(new String[]{
                "powershell", "-NoProfile", "-ExecutionPolicy", "Bypass",
                "-Command", "(Get-CimInstance Win32_ComputerSystemProduct).UUID"
        });
        if (ps != null && !ps.trim().isEmpty()) {
            return cleanUUID(ps);
        }

        String biosPs = execAndRead(new String[]{
                "powershell", "-NoProfile", "-ExecutionPolicy", "Bypass",
                "-Command", "(Get-CimInstance Win32_BIOS).SerialNumber"
        });
        if (biosPs != null && !biosPs.trim().isEmpty()) {
            return biosPs.trim();
        }

        String biosWmic = execAndRead(new String[]{"wmic", "bios", "get", "serialnumber"});
        if (biosWmic != null && !biosWmic.trim().isEmpty()) {
            return biosWmic.replace("SerialNumber", "").trim();
        }

        return "";
    }

    private static String execAndRead(String[] command) {
        Process process = null;
        BufferedReader out = null;
        BufferedReader err = null;
        try {
            process = Runtime.getRuntime().exec(command);
            out = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = out.readLine()) != null) {
                sb.append(line).append('\n');
            }
            err = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            while (err.readLine() != null) {
            }
            process.waitFor();
            return sb.toString();
        } catch (Exception e) {
            return null;
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                }
            }
            if (err != null) {
                try {
                    err.close();
                } catch (IOException ignored) {
                }
            }
            if (process != null) {
                try {
                    process.destroy();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private static String cleanUUID(String raw) {
        return raw.replace("UUID", "").trim();
    }

    public static String sendPostJson(String url, String data) throws Exception {
        URL obj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();

        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/json");

        con.setDoOutput(true);
        DataOutputStream wr = new DataOutputStream(con.getOutputStream());
        wr.writeBytes(data);
        wr.flush();
        wr.close();

        int responseCode = con.getResponseCode();

        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"));
        String inputLine;
        StringBuffer response = new StringBuffer();

        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();

        return response.toString();
    }
}
