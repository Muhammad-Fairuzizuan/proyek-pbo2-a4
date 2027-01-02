package com.kelompoka4.pbo2.service;

/**
 * Login ditolak karena isian kosong atau kombinasi username dan kata sandi tidak cocok.
 */
public class LoginGagalException extends Exception {

    public LoginGagalException(String pesan) {
        super(pesan);
    }
}
