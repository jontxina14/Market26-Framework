package bean;

import java.io.Serializable;
import java.util.List;

import domain.Sale;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("mySalesBean")
@ViewScoped
public class MySalesBean implements Serializable {

	private static final long serialVersionUID = 1L;

	@Inject
	private SessionBean userSession;

	private String bilaketa = "";
	private List<Sale> salmentak;
	private String mezua;

	private void kargatu() {
		if (!userSession.isLoggedIn()) return;
		salmentak = FacadeBean.getBusinessLogic().getSalesBySeller(userSession.getEmail(), bilaketa == null ? "" : bilaketa);
		mezua = salmentak.isEmpty() ? "Ez da produkturik aurkitu" : "";
	}

	public String bilatu() {
		kargatu();
		return null;
	}

	public String getBilaketa() { return bilaketa; }
	public void setBilaketa(String bilaketa) { this.bilaketa = bilaketa; }
	public List<Sale> getSalmentak() { return salmentak; }
	public String getMezua() { return mezua; }
}