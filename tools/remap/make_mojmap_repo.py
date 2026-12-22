#!/usr/bin/env python3
"""
Builds a fake "yarn" mappings jar whose names are the official Mojang names, so that Loom's
`migrateMappings` can translate Yarn-named sources into Mojang-named sources.

Usage: make_mojmap_repo.py <localrepo dir> <artifact dir>
Writes:
  <localrepo>/net/fabricmc/yarn/1.21.11+mojmap/yarn-1.21.11+mojmap-v2.jar
  <artifact>/mojmap.tiny   (intermediary -> mojang)
  <artifact>/yarn.tiny     (intermediary -> yarn)
  <artifact>/client.txt    (official Mojang proguard mappings)
"""
import io, json, os, re, shutil, sys, urllib.request, zipfile

MC = "1.21.11"
YARN = "1.21.11+build.6"
NEW_VER = MC + "+mojmap"


def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": "daamky-remap"})
    with urllib.request.urlopen(req, timeout=120) as r:
        return r.read()


def read_tiny_from_jar(data):
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        return z.read("mappings/mappings.tiny").decode("utf8")


def parse_tiny_v2(text):
    """Returns (namespaces, classes) where classes = list of dict(names=[..], fields=[(desc,[names])], methods=[...])."""
    lines = text.split("\n")
    head = lines[0].split("\t")
    assert head[0] == "tiny" and head[1] == "2", "not tiny v2"
    ns = head[3:]
    classes = []
    cur = None
    for ln in lines[1:]:
        if not ln:
            continue
        if ln.startswith("c\t"):
            cur = {"names": ln.split("\t")[1:], "fields": [], "methods": []}
            classes.append(cur)
        elif ln.startswith("\tf\t") and cur is not None:
            p = ln.split("\t")
            cur["fields"].append((p[2], p[3:]))
        elif ln.startswith("\tm\t") and cur is not None:
            p = ln.split("\t")
            cur["methods"].append((p[2], p[3:]))
        # parameters, locals and comments (deeper indent) are ignored
    return ns, classes


PRIM = {"int": "I", "long": "J", "boolean": "Z", "byte": "B", "char": "C",
        "short": "S", "float": "F", "double": "D", "void": "V"}


def parse_proguard(text):
    """Returns list of (mojang_class, obf_class, fields[(name,type,obf)], methods[(name,ret,args,obf)]) with dotted names."""
    out = []
    cur = None
    for ln in text.split("\n"):
        if not ln or ln.startswith("#"):
            continue
        if not ln.startswith(" "):
            m = re.match(r"^(\S+) -> (\S+):$", ln)
            if m:
                cur = (m.group(1), m.group(2), [], [])
                out.append(cur)
            continue
        if cur is None:
            continue
        s = ln.strip()
        m = re.match(r"^(?:\d+:\d+:)?(.+?) (\S+?)\((.*?)\)(?::\d+:\d+)? -> (\S+)$", s)
        if m:
            args = [a for a in m.group(3).split(",") if a]
            cur[3].append((m.group(2), m.group(1), args, m.group(4)))
            continue
        m = re.match(r"^(\S+) (\S+) -> (\S+)$", s)
        if m:
            cur[2].append((m.group(2), m.group(1), m.group(3)))
    return out


def main():
    repo, art = sys.argv[1], sys.argv[2]
    os.makedirs(art, exist_ok=True)

    manifest = json.loads(get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
    vurl = next(v["url"] for v in manifest["versions"] if v["id"] == MC)
    vjson = json.loads(get(vurl))
    client_txt = get(vjson["downloads"]["client_mappings"]["url"]).decode("utf8")
    open(os.path.join(art, "client.txt"), "w", encoding="utf8").write(client_txt)

    inter_jar = get("https://maven.fabricmc.net/net/fabricmc/intermediary/%s/intermediary-%s-v2.jar" % (MC, MC))
    inter_txt = read_tiny_from_jar(inter_jar)
    yarn_jar = get("https://maven.fabricmc.net/net/fabricmc/yarn/%s/yarn-%s-v2.jar" % (YARN, YARN))
    yarn_txt = read_tiny_from_jar(yarn_jar)
    open(os.path.join(art, "yarn.tiny"), "w", encoding="utf8").write(yarn_txt)

    ns, icl = parse_tiny_v2(inter_txt)
    assert ns[0] == "official" and ns[1] == "intermediary", ns
    off2int_cls = {}
    off2int_field = {}
    off2int_method = {}
    for c in icl:
        o, i = c["names"][0], c["names"][1]
        off2int_cls[o] = i
        for d, n in c["fields"]:
            off2int_field[(o, n[0], d)] = n[1]
        for d, n in c["methods"]:
            off2int_method[(o, n[0], d)] = n[1]

    pg = parse_proguard(client_txt)
    moj2off = {m.replace(".", "/"): o.replace(".", "/") for m, o, _, _ in pg}

    def tdesc(t):
        dims = 0
        while t.endswith("[]"):
            dims += 1
            t = t[:-2]
        if t in PRIM:
            b = PRIM[t]
        else:
            b = "L" + moj2off.get(t.replace(".", "/"), t.replace(".", "/")) + ";"
        return "[" * dims + b

    def off_to_int_desc(d):
        return re.sub(r"L([^;]+);", lambda m: "L" + off2int_cls.get(m.group(1), m.group(1)) + ";", d)

    lines = ["tiny\t2\t0\tintermediary\tnamed"]
    n_cls = n_f = n_m = 0
    for moj, off, fields, methods in sorted(pg, key=lambda x: off2int_cls.get(x[1].replace(".", "/"), "~")):
        offc = off.replace(".", "/")
        intc = off2int_cls.get(offc)
        if intc is None:
            continue
        lines.append("c\t%s\t%s" % (intc, moj.replace(".", "/")))
        n_cls += 1
        for name, typ, obf in fields:
            d = tdesc(typ)
            iname = off2int_field.get((offc, obf, d))
            if iname:
                lines.append("\tf\t%s\t%s\t%s" % (off_to_int_desc(d), iname, name))
                n_f += 1
        for name, ret, args, obf in methods:
            d = "(" + "".join(tdesc(a) for a in args) + ")" + tdesc(ret)
            iname = off2int_method.get((offc, obf, d))
            if iname:
                lines.append("\tm\t%s\t%s\t%s" % (off_to_int_desc(d), iname, name))
                n_m += 1
    tiny = "\n".join(lines) + "\n"
    open(os.path.join(art, "mojmap.tiny"), "w", encoding="utf8").write(tiny)
    print("classes", n_cls, "fields", n_f, "methods", n_m)

    jar_dir = os.path.join(repo, "net", "fabricmc", "yarn", NEW_VER)
    os.makedirs(jar_dir, exist_ok=True)
    jar = os.path.join(jar_dir, "yarn-%s-v2.jar" % NEW_VER)
    with zipfile.ZipFile(jar, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("mappings/mappings.tiny", tiny)
    print("wrote", jar)


if __name__ == "__main__":
    main()
