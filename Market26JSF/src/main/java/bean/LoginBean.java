package bean;

import businessLogic.BLFacade;
import domain.Seller;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("loginBean")
@RequestScoped
public class LoginBean {

	@Inject
	private SessionBean userSession;

	private String email;
	private String pasahitza;

	public String sartu() {
		try {
			BLFacade facade = FacadeBean.getBusinessLogic();
			Seller u = facade.login(email, pasahitza);
			if (u == null) {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Email edo pasahitz okerra."));
				return null;
			}
			userSession.login(u.getEmail(), u.getName());
			return "Hasiera?faces-redirect=true";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(e.getMessage() != null ? e.getMessage() : "Errorea: " + e));
			return null;
		}
	}

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getPasahitza() { return pasahitza; }
	public void setPasahitza(String pasahitza) { this.pasahitza = pasahitza; }
}