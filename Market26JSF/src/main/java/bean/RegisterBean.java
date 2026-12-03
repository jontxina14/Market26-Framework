package bean;

import businessLogic.BLFacade;
import domain.Seller;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("registerBean")
@RequestScoped
public class RegisterBean {

	@Inject
	private SessionBean userSession;

	private String email;
	private String izena;
	private String pasahitza;
	private String pasahitza2;

	public String erregistratu() {
		FacesContext ctx = FacesContext.getCurrentInstance();

		if (!pasahitza.equals(pasahitza2)) {
			ctx.addMessage(null, new FacesMessage("Pasahitzak ez datoz bat."));
			return null;
		}
		try {
			BLFacade facade = FacadeBean.getBusinessLogic();
			if (facade.isRegistered(email)) {
				ctx.addMessage(null, new FacesMessage("Email hori dagoeneko erregistratuta dago."));
				return null;
			}
			facade.register(new Seller(email, izena, pasahitza));
			userSession.login(email, izena); 
			return "Hasiera?faces-redirect=true";
		} catch (Exception e) {
			e.printStackTrace();
			ctx.addMessage(null, new FacesMessage("Errorea: " + e));
			return null;
		}
	}

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getIzena() { return izena; }
	public void setIzena(String izena) { this.izena = izena; }
	public String getPasahitza() { return pasahitza; }
	public void setPasahitza(String pasahitza) { this.pasahitza = pasahitza; }
	public String getPasahitza2() { return pasahitza2; }
	public void setPasahitza2(String pasahitza2) { this.pasahitza2 = pasahitza2; }
}