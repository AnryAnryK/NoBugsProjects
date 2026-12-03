package org.example.mockInterview.me.at20261201;

public abstract class Transport {
	private final String name;

	public Transport(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	public String toString() {
		return getName();
	}

	public abstract void move();
}
