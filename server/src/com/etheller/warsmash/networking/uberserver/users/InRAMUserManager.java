package com.etheller.warsmash.networking.uberserver.users;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.warsmash.uberserver.PasswordResetFailureReason;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class InRAMUserManager implements UserManager {

	private static final String LEGACY_USER_TAG = "com.etheller.warsmash.networking.uberserver.users.UserImpl";

	private final List<UserImpl> users;
	private final PasswordAuthentication passwordAuthentication = new
			PasswordAuthentication(17);
	private final transient Gson gson = new com.google.gson.Gson();

	public InRAMUserManager() {
		final File usersFile = new java.io.File("users.db");
		if (!usersFile.exists()) {
			this.users = new ArrayList<>();
		} else {
			this.users = readUsers(usersFile);
			for (int userIndex = 0; userIndex < this.users.size(); userIndex++) {
				this.users.get(userIndex).resumeTransientFields(this);
			}
		}
	}

	private List<UserImpl> readUsers(final File usersFile) {
		final StringBuilder content = new java.lang.StringBuilder();
		try (FileReader reader = new java.io.FileReader(usersFile)) {
			final char[] buffer = new char[1024];
			int read = reader.read(buffer);
			while (read > 0) {
				content.append(buffer, 0, read);
				read = reader.read(buffer);
			}
		} catch (final IOException e) {
			throw new java.lang.RuntimeException(e);
		}
		final String text = content.toString().trim();
		if (text.isEmpty()) {
			return new ArrayList<>();
		}
		final UserImpl[] storedUsers;
		if (text.startsWith("<")) {
			storedUsers = this.gson.fromJson(readLegacyArchive(usersFile), UserImpl[].class);
			writeUsersJson(this.gson.toJson(storedUsers));
		} else {
			storedUsers = this.gson.fromJson(text, UserImpl[].class);
		}
		if (storedUsers == null) {
			return new ArrayList<>();
		}
		return new ArrayList<>(Arrays.asList(storedUsers));
	}

	// 读取旧版 XStream XML 存档并转成 Gson 树，随后由 readUsers 一次性写回 JSON
	private JsonArray readLegacyArchive(final File usersFile) {
		try {
			final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
			final Document document = factory.newDocumentBuilder().parse(usersFile);
			final NodeList userNodes = document.getElementsByTagName(LEGACY_USER_TAG);
			final JsonArray users = new com.google.gson.JsonArray();
			for (int index = 0; index < userNodes.getLength(); index++) {
				final Element node = (Element) userNodes.item(index);
				final JsonObject user = new com.google.gson.JsonObject();
				user.addProperty("username", childText(node, "username"));
				user.addProperty("passwordHash", childText(node, "passwordHash"));
				user.addProperty("id", Integer.parseInt(childText(node, "id")));
				user.add("userStats", childNumbers(node, "userStats",
						new String[] { "gamesPlayed", "gamesWon", "gamesLost" }));
				user.add("userRanking", childNumbers(node, "userRanking",
						new String[] { "rankedGamesWon", "rankedGamesLost", "rankedGamesPlayed" }));
				user.addProperty("level", Integer.parseInt(childText(node, "level")));
				user.addProperty("experience", Integer.parseInt(childText(node, "experience")));
				final JsonArray friends = new com.google.gson.JsonArray();
				final Element friendNode = child(node, "friendUsernames");
				if (friendNode != null) {
					final NodeList friendNames = friendNode.getElementsByTagName("string");
					for (int friendIndex = 0; friendIndex < friendNames.getLength(); friendIndex++) {
						friends.add(friendNames.item(friendIndex).getTextContent());
					}
				}
				user.add("friendUsernames", friends);
				users.add(user);
			}
			return users;
		} catch (final IOException | ParserConfigurationException | SAXException e) {
			throw new java.lang.IllegalStateException("cannot read the legacy XStream user archive", e);
		}
	}

	private Element child(final Element parent, final String tag) {
		final NodeList matches = parent.getElementsByTagName(tag);
		if (matches.getLength() == 0) {
			return null;
		}
		return (Element) matches.item(0);
	}

	private String childText(final Element parent, final String tag) {
		final Element element = child(parent, tag);
		return element == null ? "" : element.getTextContent();
	}

	private JsonObject childNumbers(final Element parent, final String tag, final String[] fields) {
		final JsonObject numbers = new com.google.gson.JsonObject();
		final Element element = child(parent, tag);
		for (int fieldIndex = 0; fieldIndex < fields.length; fieldIndex++) {
			final String value = element == null ? "0" : childText(element, fields[fieldIndex]);
			numbers.addProperty(fields[fieldIndex], Integer.parseInt(value.isEmpty() ? "0" : value));
		}
		return numbers;
	}

	@Override
	public UserImpl getUserByName(final String username) {
		for (final UserImpl user : this.users) {
			if (user.getUsername().equals(username)) {
				return user;
			}
		}
		return null;
	}

	@Override
	public UserImpl createUser(final String username, final char[] password) {
		for (final UserImpl user : this.users) {
			if (user.getUsername().equals(username)) {
				return null;
			}
		}
		final String passwordHash = this.passwordAuthentication.hash(password);
		// 待办：若给用户提供删除账号的方式，就要修，不能用 size+1
		final int userId = this.users.size() + 1;
		final UserImpl user = new
				UserImpl(username, passwordHash, userId,
						this.passwordAuthentication.hash(Integer.toHexString(userId + 0xFFFFFF00).toCharArray()), this);
		this.users.add(user);
		storeToHDD();
		return user;
	}

	private void storeToHDD() {
		final String usersJson = this.gson.toJson(this.users);
		synchronized (this.users) {
			writeUsersJson(usersJson);
		}
	}

	private void writeUsersJson(final String json) {
		try (PrintWriter writer = new java.io.PrintWriter("users.db")) {
			writer.print(json);
		} catch (final FileNotFoundException e) {
			throw new java.lang.RuntimeException(e);
		}
	}

	@Override
	public void passwordReset(final String username, final char[] password, final char[] newPassword,
			final PasswordResetListener authenticationListener) {
		final UserImpl user = getUserByName(username);
		if (user != null) {
			if (PasswordAuthentication.authenticate(password, user.getPasswordHash())) {
				user.setPasswordHash(this.passwordAuthentication.hash(newPassword));
				authenticationListener.resetOk();
			} else {
				authenticationListener.resetFailed(PasswordResetFailureReason.INVALID_CREDENTIALS);
			}
		} else {
			authenticationListener.resetFailed(PasswordResetFailureReason.UNKNOWN_USER);
		}
	}

	@Override
	public void notifyUsersUpdated() {
		storeToHDD();
	}
}
