package mz.org.csaude.mentoring.util;

import android.content.Context;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import mz.org.csaude.mentoring.R;

/**
 * Converte os erros de autenticação em mensagens claras para o utilizador.
 * Mensagens de negócio já preparadas para o utilizador (perfil em falta, utilizador inactivo, ...)
 * são mostradas tal como estão; erros técnicos são traduzidos para uma mensagem adequada.
 */
public final class AuthErrorMapper {

    private static final Pattern HTTP_CODE = Pattern.compile("HTTP (\\d{3})");

    private static final int[] USER_FACING_MESSAGES = {
            R.string.error_user_without_role,
            R.string.error_user_not_mentor,
            R.string.error_user_inactive_login,
            R.string.user_inactive,
            R.string.server_unavailable
    };

    private AuthErrorMapper() {}

    public static String map(Context context, String errorMsg) {

        if (errorMsg == null || errorMsg.trim().isEmpty()) {
            return context.getString(R.string.error_generic);
        }

        for (int resId : USER_FACING_MESSAGES) {
            if (errorMsg.equals(context.getString(resId))) {
                return errorMsg;
            }
        }

        String lower = errorMsg.toLowerCase();
        Matcher matcher = HTTP_CODE.matcher(errorMsg);
        int code = matcher.find() ? Integer.parseInt(matcher.group(1)) : -1;

        if (code == 401 || lower.contains("unauthorized")) {
            return context.getString(R.string.error_invalid_credentials);
        }

        if (code == 403 || lower.contains("forbidden")) {
            return context.getString(R.string.error_unauthorized);
        }

        if (code >= 500) {
            return context.getString(R.string.error_server, code);
        }

        if (lower.contains("timeout")
                || lower.contains("timed out")
                || lower.contains("network")
                || lower.contains("unable to resolve host")
                || lower.contains("failed to connect")
                || lower.contains("connection")) {
            return context.getString(R.string.error_network);
        }

        return context.getString(R.string.error_generic);
    }
}
