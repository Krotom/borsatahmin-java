package com.borsatahmin.util;

import java.util.Arrays;
import java.util.List;

/**
 * Utility class for managing stock ticker lists
 */
public class StockTickers {

    /**
     * Get comprehensive BIST stock list
     */
    public static List<String> getBISTTickers() {
        return Arrays.asList(
                // BIST 30 Core Stocks
                "THYAO.IS", "AKBNK.IS", "GARAN.IS", "ISCTR.IS", "KCHOL.IS", "SAHOL.IS",
                "TCELL.IS", "TUPRS.IS", "BIMAS.IS", "ASELS.IS", "HALKB.IS", "VAKBN.IS",
                "SISE.IS", "PETKM.IS", "KOZAL.IS", "KOZAA.IS", "EREGL.IS", "ARCLK.IS",
                "TOASO.IS", "PGSUS.IS", "MGROS.IS", "TAVHL.IS", "OYAKC.IS", "DOHOL.IS",

                // Banking & Finance
                "YKBNK.IS", "TSKB.IS", "ICBCT.IS", "ALBRK.IS", "SKBNK.IS", "KLNMA.IS", "GOZDE.IS",

                // Technology & Software
                "TTKOM.IS", "NETAS.IS", "LOGO.IS", "KRONT.IS", "INDES.IS", "ARENA.IS",
                "DESPC.IS", "SMART.IS", "LINK.IS", "ESCOM.IS", "PATEK.IS",

                // Industrial & Manufacturing
                "OTKAR.IS", "FROTO.IS", "KARSN.IS", "VESTL.IS", "CEMTS.IS", "AKSA.IS",
                "PARSN.IS", "IHLAS.IS", "IHEVA.IS", "IHLGM.IS", "KARTN.IS", "KLMSN.IS", "KONYA.IS",

                // Energy & Utilities
                "TRGYO.IS", "AKSEN.IS", "AKENR.IS", "ZOREN.IS", "ENKAI.IS", "GESAN.IS",
                "AYGAZ.IS", "ODAS.IS", "SNGYO.IS", "TKNSA.IS", "ENJSA.IS", "EPLAS.IS",
                "EGGUB.IS", "EGSER.IS",

                // Retail & Consumer Goods
                "SOKM.IS", "MAVI.IS", "BIZIM.IS", "CRFSA.IS", "ULKER.IS", "KNFRT.IS",
                "PETUN.IS", "MPARK.IS", "METUR.IS",

                // Construction & Real Estate
                "GLYHO.IS", "RYGYO.IS", "VKGYO.IS", "ISGYO.IS", "AVGYO.IS", "DGGYO.IS",
                "EKGYO.IS", "FMIZP.IS", "GRNYO.IS", "HLGYO.IS", "ISFIN.IS",

                // Healthcare & Pharmaceuticals
                "DEVA.IS", "ECILC.IS", "LKMNH.IS", "SELEC.IS", "ALKIM.IS", "DAGI.IS",
                "DOGUB.IS", "DURDO.IS", "ETYAT.IS",

                // Transportation & Logistics
                "CLEBI.IS", "DOCO.IS", "GSDHO.IS", "RYSAS.IS", "BEYAZ.IS", "BLCYT.IS",
                "BSOKE.IS", "BTCIM.IS",

                // Chemicals & Materials
                "GUBRF.IS", "BRSAN.IS", "BAGFS.IS", "DMSAS.IS", "PRKME.IS", "AKMGY.IS",
                "ALCAR.IS", "ALKA.IS",

                // Textiles & Fashion
                "YUNSA.IS", "BRMEN.IS", "HATEK.IS", "KORDS.IS", "SNKRN.IS", "ATEKS.IS",
                "ARSAN.IS", "BOSSA.IS", "BRKO.IS", "DESA.IS",

                // Food & Beverage
                "CCOLA.IS", "AEFES.IS", "BANVT.IS", "KENT.IS", "PINSU.IS", "AVOD.IS", "ERSU.IS",

                // Mining & Metals
                "CMENT.IS", "EGEEN.IS", "EGEPO.IS", "ERBOS.IS", "FENER.IS",

                // Media & Entertainment
                "IHYAY.IS", "INTEM.IS", "ISBIR.IS",

                // Additional High-Volume Stocks
                "ADEL.IS", "ADESE.IS", "AFYON.IS", "AGESA.IS", "AGHOL.IS", "AGROT.IS",
                "AHGAZ.IS", "AKFGY.IS", "AKFYE.IS", "AKSGY.IS", "AKSUE.IS", "AKYHO.IS",
                "ALARK.IS", "ALCTL.IS"
        );
    }

    /**
     * Get BIST 30 stocks only
     */
    public static List<String> getBIST30() {
        return Arrays.asList(
                "THYAO.IS", "AKBNK.IS", "GARAN.IS", "ISCTR.IS", "KCHOL.IS", "SAHOL.IS",
                "TCELL.IS", "TUPRS.IS", "BIMAS.IS", "ASELS.IS", "HALKB.IS", "VAKBN.IS",
                "SISE.IS", "PETKM.IS", "KOZAL.IS", "KOZAA.IS", "EREGL.IS", "ARCLK.IS",
                "TOASO.IS", "PGSUS.IS", "MGROS.IS", "TAVHL.IS", "OYAKC.IS", "DOHOL.IS",
                "YKBNK.IS", "TTKOM.IS", "OTKAR.IS", "FROTO.IS", "SOKM.IS", "ULKER.IS"
        );
    }

    /**
     * Get banking sector stocks
     */
    public static List<String> getBankingStocks() {
        return Arrays.asList(
                "AKBNK.IS", "GARAN.IS", "HALKB.IS", "ISCTR.IS", "VAKBN.IS", "YKBNK.IS",
                "TSKB.IS", "ICBCT.IS", "ALBRK.IS", "SKBNK.IS"
        );
    }

    /**
     * Get technology sector stocks
     */
    public static List<String> getTechnologyStocks() {
        return Arrays.asList(
                "TCELL.IS", "TTKOM.IS", "NETAS.IS", "LOGO.IS", "KRONT.IS", "INDES.IS",
                "ARENA.IS", "DESPC.IS", "SMART.IS", "LINK.IS"
        );
    }
}
