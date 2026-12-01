
package interdisciplinar.com.interdisciplinar.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CompraForm {

    private Integer idPartida;

    private List<IngressoCompraForm> ingressos = new ArrayList<>();

}
