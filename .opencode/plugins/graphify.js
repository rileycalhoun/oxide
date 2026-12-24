// Graphify gate for OpenCode 1 and OpenCode 2.
// Blocks read/grep/edit-class tool calls in any repository that has
// graphify-out/graph.json until a graphify lookup has been run in the session.
import { existsSync, readdirSync } from "fs";
import { basename, isAbsolute, join, relative, resolve } from "path";

const SKIP_DIRS = new Set([
  ".git",
  ".cache",
  ".cargo",
  ".dart_tool",
  ".pub-cache",
  "build",
  "dist",
  "graphify-out",
  "node_modules",
  "target",
  "vendor",
  "__pycache__",
]);

const FILE_TOOLS = new Set([
  "read",
  "read_file",
  "grep",
  "glob",
  "edit",
  "edit_file",
  "write",
  "write_file",
  "patch",
  "apply_patch",
  "multiedit",
]);
const CMD_TOOLS = new Set(["shell", "bash", "execute"]);

const GRAPHIFY_COMMAND =
  /\bgraphify\s+(?:query|outline|def|callers|callees|chain|importers|tests|path|explain|section|update|add|search|rebuild|merge|label|hook|watch)\b|\bgraphify\s+--|\bpython3?\s+-m\s+graphify\b/i;
const READ_OR_SEARCH =
  /\b(?:rg|ripgrep|grep|egrep|fgrep|ag|ack|cat|bat|less|more|sed|awk|head|tail|nl|wc|diff|find|fd|tree)\b|\bgit\s+(?:grep|show|diff|log\s+-p)\b/i;
const MUTATE =
  /\b(?:rm|mv|cp|tee|touch|chmod|chown|truncate|sed\s+-i|perl\s+-pi|python3?\s+-|node\s+-e|bun\s+-e)\b|(?:^|[^<])>\s*[^&\s]/i;

const state = (globalThis.__graphifyGateState ??= {
  used: new Map(),
  repos: new Map(),
});

function hasGraph(dir) {
  return existsSync(join(dir, "graphify-out", "graph.json"));
}

function discoverRepos(root) {
  const cached = state.repos.get(root);
  if (cached && Date.now() - cached.at < 10000) return cached.dirs;
  const dirs = [];
  const walk = (dir, depth) => {
    if (depth > 5) return;
    if (hasGraph(dir)) {
      dirs.push(resolve(dir));
      return;
    }
    let entries = [];
    try {
      entries = readdirSync(dir, { withFileTypes: true });
    } catch {
      return;
    }
    for (const entry of entries) {
      if (!entry.isDirectory() || SKIP_DIRS.has(entry.name)) continue;
      if (entry.name.startsWith(".") && entry.name !== ".opencode") continue;
      walk(join(dir, entry.name), depth + 1);
    }
  };
  try {
    walk(root, 0);
  } catch {}
  state.repos.set(root, { at: Date.now(), dirs });
  return dirs;
}

function nearestRepo(path, directory) {
  let cur = isAbsolute(path) ? resolve(path) : resolve(directory, path);
  while (true) {
    if (hasGraph(cur)) return cur;
    const parent = resolve(cur, "..");
    if (parent === cur) return null;
    cur = parent;
  }
}

function pathFromInput(input) {
  if (!input || typeof input !== "object") return null;
  for (const key of ["filePath", "file_path", "path", "file", "filename", "directory", "cwd", "workdir"]) {
    if (typeof input[key] === "string" && input[key]) return input[key];
  }
  return null;
}

function stringifyInput(input) {
  if (typeof input === "string") return input;
  try {
    return JSON.stringify(input ?? {});
  } catch {
    return String(input ?? "");
  }
}

function isExemptPath(rawPath, repo, directory) {
  if (!rawPath) return false;
  const abs = isAbsolute(rawPath) ? resolve(rawPath) : resolve(directory, rawPath);
  const rel = relative(repo, abs).replace(/\\/g, "/");
  if (rel.startsWith("..") || isAbsolute(rel)) return false;
  return (
    rel === "AGENTS.md" ||
    rel.endsWith("/AGENTS.md") ||
    rel === ".gitignore" ||
    rel.startsWith(".opencode/") ||
    rel.startsWith("graphify-out/")
  );
}

function reposInText(text, repos) {
  const hit = new Set();
  for (const repo of repos) {
    if (text.includes(repo)) {
      hit.add(repo);
      continue;
    }
    const name = basename(repo).replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
    if (new RegExp("(^|[^A-Za-z0-9_.-])" + name + "(?=$|[^A-Za-z0-9_.-])").test(text)) {
      hit.add(repo);
    }
  }
  return hit;
}

function usedFor(sessionKey) {
  let set = state.used.get(sessionKey);
  if (!set) {
    set = new Set();
    state.used.set(sessionKey, set);
  }
  return set;
}

function shouldProtect(tool, input, text) {
  if (FILE_TOOLS.has(tool)) return true;
  if (!CMD_TOOLS.has(tool)) return false;
  if (tool === "execute") {
    if (/\btools\.(?:read|read_file|grep|glob|edit|edit_file|write|write_file|patch|apply_patch|multiedit)\b/.test(text)) {
      return true;
    }
    return READ_OR_SEARCH.test(text) || MUTATE.test(text);
  }
  const command = typeof input?.command === "string" ? input.command : text;
  return READ_OR_SEARCH.test(command) || MUTATE.test(command);
}

function gate(tool, input, sessionID, directory) {
  if (process.env.GRAPHIFY_SKIP_GATE === "1") return undefined;
  const t = String(tool || "").toLowerCase();
  const inputText = stringifyInput(input);
  const repos = [...discoverRepos(directory)];
  const cwdRepo = nearestRepo(".", directory);
  if (cwdRepo && !repos.includes(cwdRepo)) repos.push(cwdRepo);
  if (repos.length === 0) return undefined;

  const sessionKey = sessionID ? String(sessionID) : "dir:" + directory;
  const used = usedFor(sessionKey);

  if (t.includes("graphify")) {
    for (const repo of repos) used.add(repo);
    return undefined;
  }

  const isFileTool = FILE_TOOLS.has(t);
  const isCmdTool = CMD_TOOLS.has(t);
  if (!isFileTool && !isCmdTool) return undefined;

  let targets = new Set();
  let rawPath = null;
  if (isFileTool) {
    rawPath = pathFromInput(input);
    const repo = nearestRepo(rawPath || ".", directory);
    if (repo) {
      targets.add(repo);
      if (isExemptPath(rawPath, repo, directory)) return undefined;
    } else if (!rawPath && (t === "grep" || t === "glob")) {
      for (const r of repos) targets.add(r);
    }
  } else {
    targets = reposInText(inputText, repos);
    if (cwdRepo) targets.add(cwdRepo);
  }
  if (targets.size === 0) return undefined;

  if (GRAPHIFY_COMMAND.test(inputText)) {
    for (const repo of targets) used.add(repo);
    return undefined;
  }
  if (!shouldProtect(t, input, inputText)) return undefined;

  const blocked = [...targets].filter((repo) => !used.has(repo));
  if (blocked.length === 0) return undefined;
  const names = blocked.map((repo) => basename(repo) || repo).join(", ");
  throw new Error(
    "[graphify-gate] " +
      names +
      " has graphify-out/graph.json. Run a graphify lookup in that repo before " +
      t +
      ': e.g. "graphify outline <file>", "graphify def <symbol>", "graphify callers <symbol>", or "graphify query \"<question>\"". graphify is on PATH; retry this tool call after the graphify lookup.'
  );
}

const locationHash = [...import.meta.url].reduce(
  (hash, ch) => (Math.imul(hash, 31) + ch.charCodeAt(0)) >>> 0,
  7
);

export default {
  id: "graphify-gate-" + locationHash.toString(16),

  // OpenCode 2
  async setup(ctx) {
    const directory = ctx?.location?.directory || process.cwd();
    if (ctx?.tool?.hook) {
      ctx.tool.hook("execute.before", (event) => {
        gate(event?.tool, event?.input, event?.sessionID, directory);
      });
    }
  },

  // OpenCode 1
  async server({ directory }) {
    return {
      "tool.execute.before": async (input, output) => {
        gate(input?.tool, output?.args, input?.sessionID, directory);
      },
    };
  },
};
