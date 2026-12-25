/*
 * Copyright 2026 Intave
 *
 * This software is licensed under the PolyForm Perimeter License 1.0.0.
 * You may use this software for any purpose, except for providing to
 * others any product that competes with the software.
 *
 * A copy of the license is available at:
 *   https://polyformproject.org/licenses/perimeter/1.0.0/
 */

package ac.intave.cloud.protocol.packets.player;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import ac.intave.cloud.protocol.AttestedJsonPacket;
import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.Identity;
import ac.intave.cloud.protocol.listener.Serverbound;

import java.io.IOException;

public final class ServerboundPlayerLogin extends AttestedJsonPacket<Serverbound> {
	private static final String UNKNOWN_CLIENT_BRAND = "Unknown";

	private Identity identity;
	private long requestedId;
	private int playerVersion;
	private String serverVersion;
	private String clientBrand = UNKNOWN_CLIENT_BRAND;

	@Override
	public boolean flushImmediately() {
		return true;
	}

	public ServerboundPlayerLogin() {
		super(Direction.SERVERBOUND, "PLAYER_LOGIN", "1");
	}

	public ServerboundPlayerLogin(
		Identity identity,
		int playerVersion,
		String serverVersion
	) {
		this(identity, -1, playerVersion, serverVersion, UNKNOWN_CLIENT_BRAND);
	}

	public ServerboundPlayerLogin(
		Identity identity,
		int playerVersion,
		String serverVersion,
		String clientBrand
	) {
		this(identity, -1, playerVersion, serverVersion, clientBrand);
	}

	public ServerboundPlayerLogin(
		Identity identity,
		long requestedId,
		int playerVersion,
		String serverVersion
	) {
		this(identity, requestedId, playerVersion, serverVersion, UNKNOWN_CLIENT_BRAND);
	}

	public ServerboundPlayerLogin(
		Identity identity,
		long requestedId,
		int playerVersion,
		String serverVersion,
		String clientBrand
	) {
		this();
		this.identity = identity;
		this.requestedId = requestedId;
		this.playerVersion = playerVersion;
		this.serverVersion = serverVersion;
		this.clientBrand = clientBrandOrUnknown(clientBrand);
	}

	@Override
	public void serializeAttested(JsonWriter writer) {
		try {
			writer.beginObject();
			writer.name("identity");
			identity.serialize(writer);
			writer.name("requestedId").value(requestedId);
			writer.name("playerVersion").value(playerVersion);
			writer.name("serverVersion").value(serverVersion);
			writer.name("clientBrand").value(clientBrand);
			writer.endObject();
		} catch (IOException exception) {
			throw new RuntimeException(exception);
		}
	}

	@Override
	public void deserializeAttested(JsonReader reader) {
		try {
			reader.beginObject();
			while (reader.hasNext()) {
				switch (reader.nextName()) {
					case "identity":
						identity = Identity.from(reader);
						break;
					case "requestedId":
						requestedId = reader.nextLong();
						break;
					case "playerVersion":
						playerVersion = reader.nextInt();
						break;
					case "serverVersion":
						serverVersion = reader.nextString();
						break;
					case "clientBrand":
						clientBrand = clientBrandOrUnknown(reader.nextString());
						break;
					default:
						reader.skipValue();
						break;
				}
			}
			reader.endObject();
		} catch (IOException exception) {
			throw new RuntimeException(exception);
		}
	}

	public Identity identity() {
		return identity;
	}

	public long requestedId() {
		return requestedId;
	}

	public int playerVersion() {
		return playerVersion;
	}

	public String serverVersion() {
		return serverVersion;
	}

	public String clientBrand() {
		return clientBrand;
	}

	private static String clientBrandOrUnknown(String clientBrand) {
		return clientBrand == null ? UNKNOWN_CLIENT_BRAND : clientBrand;
	}
}
