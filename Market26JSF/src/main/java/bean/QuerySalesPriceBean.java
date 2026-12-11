package bean;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import configuration.UtilDate;
import domain.Sale;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("queryPriceBean")
@SessionScoped
public class QuerySalesPriceBean implements Serializable {

	private static final long serialVersionUID = 1L;

	@Inject
	private SessionBean userSession;

	private Float prezioa;
	private List<Sale> salmentak;
	private String mezua;

	public String bilatu() {
		try {
			Date today = UtilDate.trim(new Date());
			String exclude = userSession.isLoggedIn() ? userSession.getEmail() : null;
			salmentak = FacadeBean.getBusinessLogic().getPublishedSalesByPrice(prezioa, today, exclude);
			mezua = salmentak.isEmpty() ? "Ez da produkturik aurkitu" : "";
		} catch (Exception e) {
			e.printStackTrace();
			mezua = e.getMessage() != null ? e.getMessage() : e.toString();
		}
		return null;
	}

	public Float getPrezioa() { return prezioa; }
	public void setPrezioa(Float prezioa) { this.prezioa = prezioa; }
	public List<Sale> getSalmentak() { return salmentak; }
	public String getMezua() { return mezua; }
}