package com.integra.common.infrastrure.requestValidator.config;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

public class CachedBodyHttpServletRequest extends HttpServletRequestWrapper {

	private final byte[] cachedBody;

	public CachedBodyHttpServletRequest(HttpServletRequest request) throws IOException {
		super(request);
		try (ServletInputStream inputStream = request.getInputStream()) {
			this.cachedBody = inputStream.readAllBytes();
		}
	}

	@Override
	public ServletInputStream getInputStream() {
		return new CachedBodyServletInputStream(new ByteArrayInputStream(this.cachedBody));
	}

	@Override
	public BufferedReader getReader() throws IOException {
		ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(this.cachedBody);
		return new BufferedReader(new InputStreamReader(byteArrayInputStream, this.getCharacterEncoding()));
	}

	public String extractPayload() throws IOException {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(getInputStream()))) {
			return reader.lines().collect(Collectors.joining(System.lineSeparator()));
		}
	}

	private static class CachedBodyServletInputStream extends ServletInputStream {
		private final ByteArrayInputStream buffer;

		public CachedBodyServletInputStream(ByteArrayInputStream buffer) {
			this.buffer = buffer;
		}

		@Override
		public int read() {
			try {
				return buffer.read();
			} catch (Exception e) {
				throw new RuntimeException("Error reading from buffe.");
			} finally {

			}
		}

		@Override
		public boolean isFinished() {
			try {
				return buffer.available() == 0;
			} catch (Exception e) {
				throw new RuntimeException("Error while checking if buffer is finished.");
			} finally {
				
			}
		}

		@Override
		public boolean isReady() {
			return true;
		}

		@Override
		public void setReadListener(ReadListener listener) {
			throw new UnsupportedOperationException("Not supported");
		}
	}
}
