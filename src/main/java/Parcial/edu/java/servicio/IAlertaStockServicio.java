package Parcial.edu.java.servicio; 

import java.util.List;

import Parcial.edu.java.modelo.Producto;

public interface IAlertaStockServicio {

    List<String> generarAlertasStock(int umbralMinimo);

    List<Producto> obtenerProductosEnRiesgo(int umbralMinimo);
}