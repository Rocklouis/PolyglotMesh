
import { useEffect, useState } from "react";
import Editor from "@monaco-editor/react";
import { executeCode, runBenchmark } from "./services/executionService";
import "./App.css";

const STORAGE_KEY = "polyglotmesh-code-v1";

const languages = {
  Java: {
    language: "java",
    filename: "Main.java",
    icon: "J",
    code: `public class Main {
    public static void main(String[] args) {
        System.out.println("Hello from Java");
    }
}`
  },
  Python: {
    language: "python",
    filename: "main.py",
    icon: "Py",
    code: `def greet():
    print("Hello from Python")

greet()`
  },
  JavaScript: {
    language: "javascript",
    filename: "main.js",
    icon: "JS",
    code: `function greet() {
    console.log("Hello from JavaScript");
}

greet();`
  }
};

function loadSavedCodes() {
  try {
    const savedCodes = localStorage.getItem(STORAGE_KEY);

    if (savedCodes) {
      const parsedCodes = JSON.parse(savedCodes);

      return {
        Java: parsedCodes.Java ?? languages.Java.code,
        Python: parsedCodes.Python ?? languages.Python.code,
        JavaScript: parsedCodes.JavaScript ?? languages.JavaScript.code
      };
    }
  } catch (error) {
    console.error("Unable to load saved code:", error);
  }

  return {
    Java: languages.Java.code,
    Python: languages.Python.code,
    JavaScript: languages.JavaScript.code
  };
}

function App() {
  const [activeTab, setActiveTab] = useState("Java");
  const [codes, setCodes] = useState(loadSavedCodes);

  const [bindingJson, setBindingJson] = useState(
    JSON.stringify(
      {
        shared: {
          score: 80
        }
      },
      null,
      2
    )
  );

  const [output, setOutput] = useState(
    "Welcome to PolyglotMesh.\nSelect a language and write your code."
  );

  const [isConsoleOpen, setIsConsoleOpen] = useState(true);
  const [saveStatus, setSaveStatus] = useState("Saved locally");
  const [isRunning, setIsRunning] = useState(false);
  const [executionStatus, setExecutionStatus] = useState("Ready");

  const [benchmarkLanguage, setBenchmarkLanguage] = useState("python");
  const [benchmarkResult, setBenchmarkResult] = useState(null);
  const [benchmarkError, setBenchmarkError] = useState("");
  const [isBenchmarking, setIsBenchmarking] = useState(false);

  const currentLanguage = languages[activeTab];

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(codes));
      setSaveStatus("Saved locally");
    } catch (error) {
      console.error("Unable to save code:", error);
      setSaveStatus("Save failed");
    }
  }, [codes]);

  const handleEditorChange = (value) => {
    setCodes((previous) => ({
      ...previous,
      [activeTab]: value ?? ""
    }));

    setSaveStatus("Saving...");
  };

  const handleRun = async () => {
    const code = codes[activeTab];

    if (!code.trim()) {
      setOutput("Cannot execute empty code.");
      setExecutionStatus("Error");
      setIsConsoleOpen(true);
      return;
    }

    if (isRunning) {
      return;
    }

    // Data bindings are currently supported only for Python.
    let bindings = {};

    if (activeTab === "Python") {
      try {
        bindings = JSON.parse(bindingJson);

        if (
          bindings === null ||
          typeof bindings !== "object" ||
          Array.isArray(bindings)
        ) {
          throw new Error(
            "Data bindings must be a JSON object."
          );
        }
      } catch (error) {
        setOutput(
          "Invalid Data Bindings JSON.\n\n" +
          error.message
        );
        setExecutionStatus("Error");
        setIsConsoleOpen(true);
        return;
      }
    }

    setIsRunning(true);
    setExecutionStatus("Running");
    setIsConsoleOpen(true);
    setOutput(
      `Executing ${activeTab}...\n\nPlease wait.`
    );

    try {
      const result = await executeCode(
        activeTab,
        code,
        bindings
      );

      let consoleText = "";

      if (result.success) {
        consoleText = "Execution completed successfully.\n\n";

        if (result.stdout) {
          consoleText +=
            `Standard Output:\n${result.stdout}\n`;
        }

        if (
  result.structuredValue !== null &&
  result.structuredValue !== undefined &&
  typeof result.structuredValue === "object"
) {
  consoleText +=
    "\nStructured Return Value:\n" +
    JSON.stringify(result.structuredValue, null, 2) +
    "\n";
} else if (result.value) {
  consoleText +=
    `\nReturn Value:\n${result.value}\n`;
}

        if (result.stderr) {
          consoleText +=
            `\nStandard Error:\n${result.stderr}\n`;
        }

        setExecutionStatus("Success");
      } else {
        consoleText = "Execution failed.\n\n";

        if (result.stdout) {
          consoleText +=
            `Standard Output:\n${result.stdout}\n`;
        }

        if (result.stderr) {
          consoleText +=
            `\nStandard Error:\n${result.stderr}\n`;
        }

        if (result.error) {
          consoleText +=
            `\nExecution Error:\n${result.error}\n`;
        }

        setExecutionStatus("Error");
      }

      // Display the bindings returned by the backend.
      if (
        activeTab === "Python" &&
        result.bindings &&
        typeof result.bindings === "object" &&
        !Array.isArray(result.bindings)
      ) {
        setBindingJson(
          JSON.stringify(result.bindings, null, 2)
        );

        consoleText +=
          "\nUpdated Data Bindings:\n" +
          JSON.stringify(result.bindings, null, 2);
      }

      setOutput(consoleText);

    } catch (error) {
      setOutput(
        "Execution failed.\n\n" +
        "Unexpected frontend error:\n" +
        error.message
      );

      setExecutionStatus("Error");

    } finally {
      setIsRunning(false);
    }
  };

  const handleBenchmark = async () => {
    if (isBenchmarking) return;

    setIsBenchmarking(true);
    setBenchmarkError("");
    setBenchmarkResult(null);

    try {
      const result = await runBenchmark(benchmarkLanguage);
      setBenchmarkResult(result);
    } catch (error) {
      setBenchmarkError(
        error.message || "Benchmark request failed."
      );
    } finally {
      setIsBenchmarking(false);
    }
  };

  const handleReset = () => {
    const confirmed = window.confirm(
      `Restore default ${activeTab} code?`
    );

    if (!confirmed) return;

    setCodes((previous) => ({
      ...previous,
      [activeTab]: languages[activeTab].code
    }));

    setOutput(`${activeTab} code restored to default.`);
    setExecutionStatus("Ready");
    setIsConsoleOpen(true);
  };

  const handleClearOutput = () => {
    setOutput("");
    setExecutionStatus("Ready");
  };

  return (
    <div className="app">

      <header className="header">
        <div className="brand">
          <div className="brand-icon">P</div>

          <div>
            <h1>PolyglotMesh</h1>
            <p>GraalVM Multi-Language Runtime Sandbox</p>
          </div>
        </div>

        <div className="header-status">
          <span className="status-dot"></span>
          Development Environment
        </div>
      </header>

      <main className="workspace">

        <div className="workspace-heading">
          <div>
            <h2>Code Workspace</h2>
            <p>
              Write, manage and prepare multi-language programs
            </p>
          </div>

          <span className="workspace-label">
            LOCAL IDE
          </span>
        </div>

        <section className="editor-card">

          <div className="toolbar">

            <div className="tabs">
              {Object.keys(languages).map((language) => (
                <button
                  key={language}
                  className={
                    activeTab === language
                      ? "tab active"
                      : "tab"
                  }
                  onClick={() => setActiveTab(language)}
                >
                  <span className="language-icon">
                    {languages[language].icon}
                  </span>

                  {language}
                </button>
              ))}
            </div>

            <div className="toolbar-actions">

              <button
                className="console-toggle"
                onClick={() =>
                  setIsConsoleOpen(!isConsoleOpen)
                }
              >
                {isConsoleOpen ? "Hide Console" : "Show Console"}
              </button>

              <button
                className="console-toggle"
                onClick={handleReset}
              >
                Reset Code
              </button>

              <button
                className="run-button"
                onClick={handleRun}
                disabled={isRunning}
              >
                {isRunning ? "Running..." : "Run"}
              </button>

            </div>
          </div>

          <div className="file-bar">

            <div className="file-info">
              <span className="file-icon">
                {currentLanguage.icon}
              </span>

              <span>
                {currentLanguage.filename}
              </span>
            </div>

            <div className="file-meta">
              <span className="file-language">
                {activeTab}
              </span>

              <span className="execution-status">
                {executionStatus}
              </span>
            </div>

          </div>

          {activeTab === "Python" && (
            <section
              style={{
                padding: "16px 20px",
                background: "#181818",
                borderBottom: "1px solid #333"
              }}
            >
              <div
                style={{
                  display: "flex",
                  justifyContent: "space-between",
                  alignItems: "center",
                  marginBottom: "10px",
                  gap: "12px",
                  flexWrap: "wrap"
                }}
              >
                <strong style={{ color: "#e5e7eb" }}>
                  Python Data Bindings
                </strong>

                <span
                  style={{
                    color: "#9ca3af",
                    fontSize: "12px"
                  }}
                >
                  JSON input / shared Java-Python data
                </span>
              </div>

              <textarea
                aria-label="Python data bindings JSON"
                value={bindingJson}
                onChange={(event) =>
                  setBindingJson(event.target.value)
                }
                spellCheck={false}
                style={{
                  display: "block",
                  width: "100%",
                  minHeight: "110px",
                  boxSizing: "border-box",
                  resize: "vertical",
                  padding: "12px",
                  border: "1px solid #444",
                  borderRadius: "6px",
                  background: "#101010",
                  color: "#d4d4d4",
                  fontFamily: "Consolas, monospace",
                  fontSize: "13px",
                  lineHeight: "1.6",
                  outline: "none"
                }}
              />

              <p
                style={{
                  color: "#9ca3af",
                  fontSize: "12px",
                  margin: "8px 0 0"
                }}
              >
                Edit the initial values here. Python can modify
                these values, and the updated bindings will
                appear here after execution.
              </p>
            </section>
          )}

          <div
            className={`workspace-panels ${
              !isConsoleOpen ? "console-hidden" : ""
            }`}
          >

            <div className="editor-container">

              <Editor
                height="560px"
                language={currentLanguage.language}
                theme="vs-dark"
                value={codes[activeTab]}
                onChange={handleEditorChange}
                options={{
                  fontSize: 15,
                  minimap: {
                    enabled: false
                  },
                  automaticLayout: true,
                  wordWrap: "on",
                  scrollBeyondLastLine: false,
                  tabSize: 4,
                  padding: {
                    top: 16
                  },
                  lineNumbers: "on",
                  folding: true,
                  suggestOnTriggerCharacters: true,
                  smoothScrolling: true,
                  cursorSmoothCaretAnimation: "on"
                }}
              />

            </div>

            {isConsoleOpen && (
              <div className="console">

                <div className="console-header">

                  <div className="console-title">
                    <span className="terminal-dot"></span>
                    TERMINAL / OUTPUT
                  </div>

                  <button onClick={handleClearOutput}>
                    Clear
                  </button>

                </div>

                <pre className="console-output">
                  {output || "No output available."}
                </pre>

              </div>
            )}

          </div>

          <footer className="editor-footer">

            <span>
              Language: {activeTab}
            </span>

            <span>
              Monaco Editor
            </span>

            <span>
              {saveStatus}
            </span>

          </footer>

        </section>

        <section className="benchmark-panel">
          <div className="benchmark-heading">
            <div>
              <h2>Runtime Benchmark</h2>
              <p>Compare GraalVM execution with local mock processing.</p>
            </div>
          </div>

          <div className="benchmark-controls">
            <label htmlFor="benchmark-language">
              Benchmark Language
            </label>

            <select
              id="benchmark-language"
              value={benchmarkLanguage}
              onChange={(event) => {
                setBenchmarkLanguage(event.target.value);
                setBenchmarkResult(null);
                setBenchmarkError("");
              }}
              disabled={isBenchmarking}
            >
              <option value="python">Python</option>
              <option value="javascript">JavaScript</option>
            </select>

            <button
              className="benchmark-button"
              onClick={handleBenchmark}
              disabled={isBenchmarking}
            >
              {isBenchmarking ? "Running Benchmark..." : "Run Benchmark"}
            </button>
          </div>

          {benchmarkError && (
            <p className="benchmark-error" role="alert">
              {benchmarkError}
            </p>
          )}

          {benchmarkResult && (
            <>
              <div className="benchmark-meta">
                <span>Warmups: {benchmarkResult.warmupIterations}</span>
                <span>Measured runs: {benchmarkResult.measuredIterations}</span>
                <span>Language: {benchmarkResult.language}</span>
              </div>

              <div className="benchmark-results">
                <div className="benchmark-card">
                  <h3>Polyglot Engine</h3>

                  <div className="benchmark-stat">
                    <span>Average</span>
                    <strong>{benchmarkResult.polyglot.averageMs} ms</strong>
                  </div>

                  <div className="benchmark-stat">
                    <span>Minimum</span>
                    <strong>{benchmarkResult.polyglot.minMs} ms</strong>
                  </div>

                  <div className="benchmark-stat">
                    <span>Maximum</span>
                    <strong>{benchmarkResult.polyglot.maxMs} ms</strong>
                  </div>
                </div>

                <div className="benchmark-card">
                  <h3>Local Mock REST-Style</h3>

                  <div className="benchmark-stat">
                    <span>Average</span>
                    <strong>{benchmarkResult.mockRest.averageMs} ms</strong>
                  </div>

                  <div className="benchmark-stat">
                    <span>Minimum</span>
                    <strong>{benchmarkResult.mockRest.minMs} ms</strong>
                  </div>

                  <div className="benchmark-stat">
                    <span>Maximum</span>
                    <strong>{benchmarkResult.mockRest.maxMs} ms</strong>
                  </div>
                </div>
              </div>

              <p className="benchmark-comparison">
                {benchmarkResult.comparisonType}
              </p>
            </>
          )}

          <p className="benchmark-disclaimer">
            The mock path performs local in-memory processing and JSON
            serialization only. It does not make an HTTP request or measure
            network latency. Polyglot measurements include context setup
            and cleanup.
          </p>
        </section>

      </main>

    </div>
  );
}

export default App;
