package com.example.stack_over_pig2.comun.c3d.fabricas;

import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;

public class FabricaTemporales {
    private int siguiente = 1;

    public Temporal nuevo(String tipo) { return new Temporal(siguiente++, tipo); }

    public int total() { return siguiente - 1; }
}