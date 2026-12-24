
const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8081";

export async function executeCode(language, code, bindings = {}) {
  if (!code.trim()) {
    return {
      success: false,
      stdout: "",
      stderr: "",
      value: "",
      structuredValue: null,
      error: "Cannot execute empty code.",
      bindings: {},
    };
  }

  try {
    const response = await fetch(`${API_BASE_URL}/api/execute`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({ language, code, bindings }),
    });

    let data;

    try {
      data = await response.json();
    } catch {
      return {
        success: false,
        stdout: "",
        stderr: "",
        value: "",
        structuredValue: null,
        error: `Backend returned an invalid response (${response.status}).`,
        bindings: {},
      };
    }

    if (!response.ok) {
      return {
        success: false,
        stdout: data.stdout ?? "",
        stderr: data.stderr ?? "",
        value: data.value ?? "",
        structuredValue: data.structuredValue ?? null,
        error:
          data.error ?? `Execution request failed (${response.status}).`,
        bindings: data.bindings ?? {},
      };
    }

    return {
      success: data.success ?? true,
      stdout: data.stdout ?? "",
      stderr: data.stderr ?? "",
      value: data.value ?? "",
      structuredValue: data.structuredValue ?? null,
      error: data.error ?? null,
      bindings: data.bindings ?? {},
    };
  } catch {
    return {
      success: false,
      stdout: "",
      stderr: "",
      value: "",
      structuredValue: null,
      error: `Backend unavailable.\n\nUnable to connect to ${API_BASE_URL}/api/execute.\n\nMake sure the execution backend is running.`,
      bindings: {},
    };
  }
}


export async function runBenchmark(language) {
  const response = await fetch(`${API_BASE_URL}/api/benchmark`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ language }),
  });

  let data;

  try {
    data = await response.json();
  } catch {
    throw new Error(
      `Backend returned an invalid response (${response.status}).`
    );
  }

  if (!response.ok) {
    throw new Error(
      data.error ?? `Benchmark request failed (${response.status}).`
    );
  }

  return data;
}
