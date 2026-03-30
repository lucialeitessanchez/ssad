package ar.gov.santafe.miydh.smgyd.views.reportes;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("dashboard")
@PageTitle("Estadísticas - Fichas")
public class DashboardView extends VerticalLayout {

    public DashboardView() {
        setSizeFull();
        setPadding(true);

        H2 titulo = new H2("Estadisiticas Fichas");

        Div charts = new Div();
        charts.getElement().setProperty("innerHTML", """
            <script src='https://cdn.jsdelivr.net/npm/chart.js'></script>

            <div style='display:flex; gap:40px; flex-wrap:wrap;'>
                <div>
                    <h4>Distribución por Género</h4>
                    <canvas id='generoChart' width='300' height='300'></canvas>
                </div>
                <div>
                    <h4>Obra Social</h4>
                    <canvas id='obraChart' width='300' height='300'></canvas>
                </div>
            </div>

            <script>
                async function cargarEstadisticas() {
                    const genero = await fetch('/api/estadisticas/genero').then(r => r.json());
                    const obra = await fetch('/api/estadisticas/obraSocial').then(r => r.json());

                    new Chart(document.getElementById('generoChart'), {
                        type: 'pie',
                        data: {
                            labels: Object.keys(genero),
                            datasets: [{
                                label: 'Cantidad',
                                data: Object.values(genero)
                            }]
                        }
                    });

                    new Chart(document.getElementById('obraChart'), {
                        type: 'bar',
                        data: {
                            labels: Object.keys(obra),
                            datasets: [{
                                label: 'Cantidad',
                                data: Object.values(obra),
                                backgroundColor: ['#4CAF50', '#F44336']
                            }]
                        }
                    });
                }
                cargarEstadisticas();
            </script>
        """);

        add(titulo, charts);
    }
}
