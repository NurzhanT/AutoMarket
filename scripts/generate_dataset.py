#!/usr/bin/env python3
"""Generate synthetic AutoMarket cars, users and implicit interactions for local performance tests."""
import argparse, json, random, urllib.request, urllib.error

def post(base, path, payload, token=None):
    data=json.dumps(payload).encode()
    headers={"Content-Type":"application/json","Accept":"application/json"}
    if token: headers["Authorization"]="Bearer "+token
    req=urllib.request.Request(base.rstrip("/")+"/api"+path,data=data,headers=headers,method="POST")
    with urllib.request.urlopen(req,timeout=30) as response:
        raw=response.read().decode()
        return json.loads(raw) if raw else None

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("--base-url",default="http://localhost:8080")
    p.add_argument("--cars",type=int,default=500)
    p.add_argument("--users",type=int,default=30)
    p.add_argument("--events",type=int,default=3000)
    p.add_argument("--seed",type=int,default=42)
    args=p.parse_args()
    random.seed(args.seed)
    brands=["Toyota","Hyundai","Kia","BMW","Mercedes-Benz","Honda","Volkswagen","Lexus","Nissan","Audi"]
    models=["Camry","Corolla","Tucson","Sportage","5 Series","C-Class","Civic","Golf","RX","Qashqai"]
    conditions=["NEW","USED"]
    cars=[]
    # Create a dedicated benchmark account; reruns should use a fresh database or unique email.
    owner=post(args.base_url,"/auth/register",{"name":"Performance Dataset Owner","email":f"perf_owner_{random.randrange(10**9)}@example.test","password":"PerfTest123"})
    owner_token=owner["token"]
    for i in range(args.cars):
        brand=brands[i%len(brands)]
        model=models[(i*3)%len(models)]
        car=post(args.base_url,"/cars",{
            "brand":brand,"model":f"{model} {i+1}","year":random.randint(2015,2026),
            "mileage":random.randint(0,180000),"fuelType":random.choice(["Petrol","Diesel","Hybrid","Electric"]),
            "transmission":random.choice(["Automatic","Manual"]),"bodyType":random.choice(["Sedan","SUV","Hatchback"]),
            "condition":random.choice(conditions),"price":random.randint(3500000,45000000),
            "currency":"KZT","description":"Synthetic performance-test listing","location":random.choice(["Astana","Almaty","Shymkent"]),"imageUrls":[]
        },owner_token)
        cars.append(car["id"])
    tokens=[]
    emails=[]
    for i in range(args.users):
        email=f"perf_user_{random.randrange(10**9)}@example.test"
        account=post(args.base_url,"/auth/register",{
            "name":f"Performance User {i+1}",
            "email":email,
            "password":"PerfTest123"
        })
        emails.append(email)
        tokens.append(account["token"])
    for _ in range(args.events):
        user_index=random.randrange(len(tokens))
        car_id=random.choice(cars)
        event_type="FAVORITE" if random.random()<0.25 else "VIEW"
        try:
            post(args.base_url,"/interactions",{"carId":car_id,"type":event_type},tokens[user_index])
        except urllib.error.HTTPError as exc:
            print("Interaction creation failed:",exc.code,exc.read().decode())
            raise
    print(json.dumps({
        "cars_created":len(cars),
        "users_created":len(tokens),
        "interaction_events_attempted":args.events,
        "sample_login_email":emails[0] if emails else None,
        "sample_login_password":"PerfTest123" if emails else None
    },indent=2))

if __name__=="__main__": main()
