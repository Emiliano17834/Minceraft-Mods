package com.emilianosr.createmcu.circuit;

import org.patryk3211.powergrid.circuits.circuitboard.ComponentCircuitBuilder;
import org.patryk3211.powergrid.circuits.components.Component;
import org.patryk3211.powergrid.circuits.schematic.ComponentFootprint;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;
import org.patryk3211.powergrid.circuits.thermal.ThermalBuilder;

public class Timer555Component extends Component {

    public Timer555Component(ComponentFootprint footprint) {
        super(footprint);
    }

    /**
     * Define el encapsulado DIP-8 (3x4 casillas en la mesa de esquemáticos)
     */
    public static ComponentFootprint createFootprint() {
        return new ComponentFootprint.Builder(3, 4)
            .withOutline()
            // Lado izquierdo (pines 1 a 4)
            .addPad(0, 0, 0, "GND", "Tierra / Masa (Pin 1)")
            .addPad(0, 1, 1, "TRIG", "Disparo / Trigger (Pin 2)")
            .addPad(0, 2, 2, "OUT", "Salida (Pin 3)")
            .addPad(0, 3, 3, "RST", "Reset (Pin 4)")
            // Lado derecho (pines 8 a 5)
            .addPad(2, 0, 7, "VCC", "Alimentación Positiva (Pin 8)")
            .addPad(2, 1, 6, "DIS", "Descarga / Discharge (Pin 7)")
            .addPad(2, 2, 5, "THR", "Umbral / Threshold (Pin 6)")
            .addPad(2, 3, 4, "CTRL", "Control (Pin 5)")
            .build();
    }

    @Override
    public void bake(PlacedComponent placed, ComponentCircuitBuilder builder, ThermalBuilder.IEmitter thermal) {
        // Establece que este componente ocupa 8 terminales eléctricas
        builder.setTerminalCount(8);
    }
}