package it.unipd.dei.webapp.servlet;


import it.unipd.dei.webapp.dao.GetUserIDbyUsernameDAO;
import it.unipd.dei.webapp.dao.GetUserPersonalInfoDAO;
import it.unipd.dei.webapp.dao.LoadComicImagesDAO;
import it.unipd.dei.webapp.dao.LoadUserPhotoDAO;
import it.unipd.dei.webapp.resources.Image;
import it.unipd.dei.webapp.resources.User;
import it.unipd.dei.webapp.resources.Comic;
import it.unipd.dei.webapp.resources.MexFromApp;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static java.lang.Integer.parseInt;

/**
 * Loads the photo of a user.
 *
 * @author comXchange
 * @version 1.00
 * @since 1.00
 */
public final class LoadPhotoServlet extends AbstractDatabaseServlet {

	/**
	 * Loads the photo of a user or a comic.
	 *
	 * @param req the HTTP request from the client.
	 * @param res the HTTP response from the server.
	 *
	 * @throws ServletException if any error occurs while executing the servlet.
	 * @throws IOException      if any error occurs in the client/server communication.
	 */
	public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {

		LogContext.setIPAddress(req.getRemoteAddr());
		LogContext.setAction("LOAD_COMIC_PHOTO");
		String op = req.getRequestURI();
		op = op.substring(op.lastIndexOf("load-photo") + 11);
		LOGGER.error("op {}",op);


		switch (op){

			case "comic":
				loadComicPhoto(req, res);
				break;
			case "user":
				loadUserPhoto(req, res);
				break;

			default:
				MexFromApp m = new MexFromApp("Unknown operation", "E4A7", "Operation not implemented");
				LOGGER.error("stacktrace {}:", m.getMessage());
		}
	}

	/**
	 * Loads the photo of a user.
	 *
	 * @param req the HTTP request from the client.
	 * @param res the HTTP response from the server.
	 */

	private void loadUserPhoto(HttpServletRequest req, HttpServletResponse res) {
		int id = Integer.MIN_VALUE;
		MexFromApp m= null;
		String username=null;

		// model
		User u = null;

		try {

			// retrieves the request parameter
			id = parseInt(req.getParameter("id"));

			LogContext.setResource(req.getParameter("id"));

			LOGGER.info("User %d",id);
			// creates a new object for accessing the database and loading the photo of a user
			u = new LoadUserPhotoDAO(getConnection(), id).access().getOutputParam();
			LOGGER.info("User {} retrieved successfully from the database", u.getUsername());
			if (u.getPhoto()!=null) {

				res.setContentType(u.getPhotoMediaType());
				res.getOutputStream().write(u.getPhoto());
				res.getOutputStream().flush();

				LOGGER.info("Photo for user {} successfully sent.", username);
			} else {
				LOGGER.info("user {} has no profile photo and/or valide MIME media type specified.", username);

				res.setStatus(HttpServletResponse.SC_NO_CONTENT);
			}

		} catch (Exception ex) {
			LOGGER.error("Unable to load the photo of the employee.", ex);
			m = new MexFromApp("Unknown operation", "E4A7", "Operation not implemented");

			res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		} finally {
			LogContext.removeIPAddress();
			LogContext.removeAction();
			LogContext.removeUser();
		}


	}

	/**
	 * Loads the photo of a comic.
	 *
	 * @param req the HTTP request from the client.
	 * @param res the HTTP response from the server.
	 */

	private void loadComicPhoto(HttpServletRequest req, HttpServletResponse res) {
		LogContext.setIPAddress(req.getRemoteAddr());
		MexFromApp m=null;

		try {

			// retrieves the reuquest parameter
//
			int id = Integer.parseInt(req.getParameter("id"));

			Image image = new LoadComicImagesDAO(getConnection(), id).access().getOutputParam();
			res.setContentType(image.getPhotoMediaType());
			res.getOutputStream().write(image.getPhoto());
			res.getOutputStream().flush();


			LOGGER.info("Photo successfully sent with id "+ id);


		} catch (Exception ex) {
			LOGGER.error("Unable to load the photo of the group.", ex);
			m=new MexFromApp("Unsupported output media type", "E4A2", "");
			res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);


		} finally {
			LogContext.removeIPAddress();
			LogContext.removeAction();
			LogContext.removeUser();
		}

	}

}





