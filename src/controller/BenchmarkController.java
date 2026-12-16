package controller;

import model.HasilSort;
import model.Transaksi;
import service.BenchmarkService;

import java.util.ArrayList;

public class BenchmarkController {
    private BenchmarkService benchmarkService;

    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    public void jalankan(Transaksi[] sumber) {
        
    }

    private void cetakTabel(ArrayList<HasilSort> hasil) {
        
    }

    private void cetakGrafikAscii(ArrayList<HasilSort> hasil, String skenario) {
        
    }
}
