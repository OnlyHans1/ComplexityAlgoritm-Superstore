package service;

import model.HasilSort;
import model.Transaksi;

import java.util.ArrayList;

public class BenchmarkService {
    private int[] UKURAN = {100, 200, 400, 600, 800, 1000, 5000, 10000, 50000, 100000};
    private SortService sortService;
    private DataService dataService;

    public BenchmarkService(SortService sortService, DataService dataService) {
        this.sortService = sortService;
        this.dataService = dataService;
    }

    public ArrayList<HasilSort> jalankanSemua(Transaksi[] sumber) {
        return new ArrayList<HasilSort>();
    }

    private void pemanasanJvm(Transaksi[] sumber) {
        
    }

    public void simpanCsv(ArrayList<HasilSort> hasil, String path) {
        
    }
}
