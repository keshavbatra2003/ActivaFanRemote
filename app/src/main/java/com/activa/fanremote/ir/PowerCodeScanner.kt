package com.activa.fanremote.ir

data class PowerScanCandidate(
    val id: String,
    val label: String,
    val hexCode: String,
    val lsbFirstPerByte: Boolean,
) {
    fun toSignal(): IrSignal = IrProtocol.necHexToSignal(
        hexCode = hexCode,
        frequencyHz = IrProtocol.DEFAULT_FREQUENCY_HZ,
        lsbFirstPerByte = lsbFirstPerByte,
    )
}

/**
 * Curated list of common Indian BLDC ceiling fan NEC power codes (both MSB and LSB wire orders).
 */
object PowerCodeScanner {
    val standard00FFKeys: List<String> = listOf(
        "0x00FFA25D", "0x00FF629D", "0x00FFE21D",
        "0x00FF22DD", "0x00FF02FD", "0x00FFC23D",
        "0x00FFE01F", "0x00FFA857", "0x00FF906F",
        "0x00FF6897", "0x00FF9867", "0x00FFB04F",
        "0x00FF30CF", "0x00FF18E7", "0x00FF7A85",
        "0x00FF10EF", "0x00FF38C7", "0x00FF5AA5",
        "0x00FF42BD", "0x00FF4AB5", "0x00FF52AD",
    )

    val candidates: List<PowerScanCandidate> = listOf(
        // Common generic Chinese/Indian BLDC OEM boards (0x00FF, 0x807F, 0x40BF, 0x20DF, 0x01FE)
        PowerScanCandidate("nec_00ff_00_msb", "Generic BLDC A1 (0x00FF00FF MSB)", "0x00FF00FF", false),
        PowerScanCandidate("nec_00ff_00_lsb", "Generic BLDC A2 (0x00FF00FF LSB)", "0x00FF00FF", true),
        PowerScanCandidate("nec_00ff_01_msb", "Generic BLDC A3 (0x00FF01FE MSB)", "0x00FF01FE", false),
        PowerScanCandidate("nec_00ff_01_lsb", "Generic BLDC A4 (0x00FF01FE LSB)", "0x00FF01FE", true),
        PowerScanCandidate("nec_00ff_a2_msb", "Generic BLDC A5 (0x00FFA25D MSB)", "0x00FFA25D", false),
        PowerScanCandidate("nec_00ff_a2_lsb", "Generic BLDC A6 (0x00FFA25D LSB)", "0x00FFA25D", true),
        PowerScanCandidate("nec_807f_01_msb", "OEM BLDC B1 (0x807F01FE MSB)", "0x807F01FE", false),
        PowerScanCandidate("nec_807f_01_lsb", "OEM BLDC B2 (0x807F01FE LSB)", "0x807F01FE", true),
        PowerScanCandidate("nec_807f_12_msb", "OEM BLDC B3 (0x807F12ED MSB)", "0x807F12ED", false),
        PowerScanCandidate("nec_807f_12_lsb", "OEM BLDC B4 (0x807F12ED LSB)", "0x807F12ED", true),
        PowerScanCandidate("nec_40bf_01_msb", "OEM BLDC C1 (0x40BF01FE MSB)", "0x40BF01FE", false),
        PowerScanCandidate("nec_40bf_01_lsb", "OEM BLDC C2 (0x40BF01FE LSB)", "0x40BF01FE", true),
        PowerScanCandidate("nec_20df_01_msb", "OEM BLDC D1 (0x20DF01FE MSB)", "0x20DF01FE", false),
        PowerScanCandidate("nec_20df_01_lsb", "OEM BLDC D2 (0x20DF01FE LSB)", "0x20DF01FE", true),
        PowerScanCandidate("nec_20df_10_msb", "OEM BLDC D3 (0x20DF10EF MSB)", "0x20DF10EF", false),
        PowerScanCandidate("nec_20df_10_lsb", "OEM BLDC D4 (0x20DF10EF LSB)", "0x20DF10EF", true),
        PowerScanCandidate("nec_10ef_01_msb", "OEM BLDC E1 (0x10EF01FE MSB)", "0x10EF01FE", false),
        PowerScanCandidate("nec_10ef_01_lsb", "OEM BLDC E2 (0x10EF01FE LSB)", "0x10EF01FE", true),
        PowerScanCandidate("nec_01fe_01_msb", "OEM BLDC F1 (0x01FE01FE MSB)", "0x01FE01FE", false),
        PowerScanCandidate("nec_01fe_01_lsb", "OEM BLDC F2 (0x01FE01FE LSB)", "0x01FE01FE", true),
        PowerScanCandidate("nec_01fe_48_msb", "OEM BLDC F3 (0x01FE48B7 MSB)", "0x01FE48B7", false),
        PowerScanCandidate("nec_01fe_48_lsb", "OEM BLDC F4 (0x01FE48B7 LSB)", "0x01FE48B7", true),
        PowerScanCandidate("nec_ff00_01_msb", "OEM BLDC G1 (0xFF0001FE MSB)", "0xFF0001FE", false),
        PowerScanCandidate("nec_ff00_01_lsb", "OEM BLDC G2 (0xFF0001FE LSB)", "0xFF0001FE", true),
        PowerScanCandidate("nec_a55a_01_msb", "Activa Alt H1 (0xA55A01FE MSB)", "0xA55A01FE", false),
        PowerScanCandidate("nec_a55a_01_lsb", "Activa Alt H2 (0xA55A01FE LSB)", "0xA55A01FE", true),
        PowerScanCandidate("nec_6b94_01_msb", "Orient/OEM J1 (0x6B9401FE MSB)", "0x6B9401FE", false),
        PowerScanCandidate("nec_6b94_01_lsb", "Orient/OEM J2 (0x6B9401FE LSB)", "0x6B9401FE", true),
        PowerScanCandidate("nec_5a95_01_msb", "Goldmedal/OEM K1 (0x5A9501FE MSB)", "0x5A9501FE", false),
        PowerScanCandidate("nec_5a95_01_lsb", "Goldmedal/OEM K2 (0x5A9501FE LSB)", "0x5A9501FE", true),
        PowerScanCandidate("nec_00f3_6e_msb", "Atomberg/OEM L1 (0x00F3916E MSB)", "0x00F3916E", false),
        PowerScanCandidate("nec_00df_98_msb", "Superfan/OEM M1 (0x00DF9867 MSB)", "0x00DF9867", false),
    )
}
