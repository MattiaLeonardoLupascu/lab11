/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package it.unibo.oop.workers02;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author matti
 */
public class MultiThreadedSumMatrix implements SumMatrix{

    private final int nthread;

    /**
     * Builds a multithreaded list sum.
     *
     * @param nthread
     *            no. of thread performing the sum.
     */
    public MultiThreadedSumMatrix(final int nthread) {
        this.nthread = nthread;
    }

    @Override
    public double sum(double[][] matrix) {

        final int size = (matrix.length + nthread - 1) / nthread;
        /*
         * Build a list of workers
         */
        final List<Worker> workers = new ArrayList<>(nthread);
        for (int i = 0; i < nthread; i++) {
            int start = i * size;
            if (start + size > matrix.length) {
                workers.add(new Worker(matrix, start, matrix.length));
            } else {
                workers.add(new Worker(matrix, start, start + size));
            }
        }

        for (final Worker w: workers) {
            w.start();
        }

        double sum = 0;
        for (final Worker worker: workers) {
            try {
                worker.join();
                sum += worker.getResult();
            } catch (final InterruptedException e) {
                throw new IllegalStateException(e);
            }
        }

        return sum;
    }

    private static class Worker implements Runnable {
        
        private final double[][] matrix;
        private final int start; 
        private final int finish;
        private final Thread thread;
        private double res;

        public Worker(final double[][] matrix, final int start, final int finish) {
            this.matrix = matrix;
            this.start = start;
            this.finish = finish;
            this.thread = new Thread(this);
        }

        void start() {
            thread.start();
        }

        void join() throws InterruptedException {
            thread.join();
        }

        @Override
        public synchronized void run() {
            if (start < matrix.length) {
                IO.println("From " + this.start + " To " + this.finish);
                for (int i = start; i < finish; i++) {
                    for (int j = 0; j < matrix[i].length; j++) {
                        res = res + matrix[i][j];
                    }
                }
            }
            
        }

        synchronized double getResult() {
            return this.res;
        }

    }
}
