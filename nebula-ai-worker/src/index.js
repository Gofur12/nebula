// Set NVIDIA_API_KEY as a Worker secret, never in the client.
export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const json = (data, status = 200) => Response.json(data, {status, headers: {"Cache-Control":"no-store"}});
    if (url.pathname !== "/chat" || request.method !== "POST") return json({error:"Not found"},404);
    if (!env.NVIDIA_API_KEY) return json({error:"AI unavailable"},503);
    if (!env.AI_LIMITER) return json({error:"Rate limiter not configured"},503);
    const limit = await env.AI_LIMITER.limit({key:request.headers.get("CF-Connecting-IP") || "unknown"});
    if (!limit.success) return json({error:"Rate limited"},429);
    let data;
    try {
      const raw = await request.text();
      if (raw.length > 16000) return json({error:"Too large"},413);
      data = JSON.parse(raw);
    } catch { return json({error:"Invalid JSON"},400); }
    if (typeof data.prompt !== "string" || !data.prompt.trim() || data.prompt.length > 2000) return json({error:"Invalid prompt"},400);
    const messages = [{role:"system",content:"You are Nebula, a friendly multilingual Minecraft assistant. Reply in the user's language. Be concise and do not claim actions you cannot perform."}];
    if (Array.isArray(data.history)) for (const m of data.history.slice(-10)) {
      if (m && ["user","assistant"].includes(m.role) && typeof m.content === "string" && m.content.length <= 2000) messages.push({role:m.role,content:m.content});
    }
    messages.push({role:"user",content:data.prompt});
    try {
      const r = await fetch("https://integrate.api.nvidia.com/v1/chat/completions", {
        method:"POST", headers:{"Authorization":"Bearer "+env.NVIDIA_API_KEY,"Content-Type":"application/json"},
        body:JSON.stringify({model:"nvidia/nemotron-3-super-120b-a12b",messages,stream:false,max_tokens:512})
      });
      if (!r.ok) return json({error:"Provider error",status:r.status},502);
      const result = await r.json();
      return json({answer:result.choices?.[0]?.message?.content || ""});
    } catch { return json({error:"Provider unavailable"},502); }
  }
};
