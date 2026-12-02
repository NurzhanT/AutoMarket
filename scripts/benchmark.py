
#!/usr/bin/env python3
"""Small repeatable HTTP benchmark; uses only Python standard library."""
import argparse, concurrent.futures, csv, json, statistics, time, urllib.error, urllib.request
from datetime import datetime

def call(url, token, timeout):
    req=urllib.request.Request(url, headers={"Accept":"application/json", **({"Authorization":"Bearer "+token} if token else {})})
    start=time.perf_counter()
    try:
        with urllib.request.urlopen(req, timeout=timeout) as response:
            response.read()
            status=response.status
    except urllib.error.HTTPError as exc:
        status=exc.code
        exc.read()
    except Exception:
        status=0
    return (time.perf_counter()-start)*1000, status

def percentile(values, p):
    values=sorted(values)
    if not values: return 0
    return values[min(len(values)-1, round((len(values)-1)*p))]

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--base-url", default="http://localhost:8080")
    parser.add_argument("--path", default="/api/recommendations")
    parser.add_argument("--token", default="")
    parser.add_argument("--requests", type=int, default=100)
    parser.add_argument("--concurrency", type=int, default=5)
    parser.add_argument("--timeout", type=int, default=15)
    parser.add_argument("--output", default="benchmark-results.csv")
    args=parser.parse_args()
    url=args.base_url.rstrip("/")+"/"+args.path.lstrip("/")
    started=time.perf_counter()
    with concurrent.futures.ThreadPoolExecutor(max_workers=args.concurrency) as pool:
        results=list(pool.map(lambda _: call(url,args.token,args.timeout), range(args.requests)))
    elapsed=time.perf_counter()-started
    latencies=[x[0] for x in results]
    statuses={}
    for _, status in results: statuses[status]=statuses.get(status,0)+1
    row={"timestamp":datetime.now().isoformat(timespec="seconds"),"url":url,
         "requests":args.requests,"concurrency":args.concurrency,
         "success":sum(1 for _,s in results if 200<=s<300),
         "errors":sum(1 for _,s in results if not 200<=s<300),
         "throughput_rps":round(args.requests/elapsed,2),
         "mean_ms":round(statistics.mean(latencies),2) if latencies else 0,
         "p50_ms":round(percentile(latencies,.50),2),"p95_ms":round(percentile(latencies,.95),2),
         "min_ms":round(min(latencies),2) if latencies else 0,
         "max_ms":round(max(latencies),2) if latencies else 0,"status_counts":json.dumps(statuses)}
    write_header=not __import__("os").path.exists(args.output)
    with open(args.output,"a",newline="",encoding="utf-8") as f:
        writer=csv.DictWriter(f,fieldnames=row.keys())
        if write_header: writer.writeheader()
        writer.writerow(row)
    print(json.dumps(row,indent=2))

if __name__=="__main__": main()
