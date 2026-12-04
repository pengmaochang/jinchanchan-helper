import json,pathlib,urllib.request,concurrent.futures,time
root=pathlib.Path('app/src/main/assets')
def fetch(pair):
 url,path=pair
 if path.exists():return
 for attempt in range(3):
  try:
   data=urllib.request.urlopen(url,timeout=25).read()
   if data[:8]!=b'\x89PNG\r\n\x1a\n':raise ValueError('not PNG')
   path.write_bytes(data);return
  except Exception:
   if attempt==2:raise
for season in [19,16]:
 d=json.load(urllib.request.urlopen(f'https://www.dataj.cc/api/web/gamedata?setId={season}',timeout=30))['data']['hero']
 seen=set();rows=[];jobs=[];folder=root/f'portraits/s{season}';folder.mkdir(parents=True,exist_ok=True)
 for h in d:
  if not h.get('isVisible') or h.get('heroType')!=0 or not 1<=int(h['price'])<=5 or h['name'] in seen:continue
  seen.add(h['name']);rows.append(dict(id=str(h['id']),name=h['name'],price=int(h['price'])));jobs.append((h['picture'],folder/(str(h['id'])+'.png')))
 with concurrent.futures.ThreadPoolExecutor(max_workers=12) as pool:list(pool.map(fetch,jobs))
 (root/f'champions_s{season}.json').write_text(json.dumps(dict(setId=season,source=f'https://www.dataj.cc/api/web/gamedata?setId={season}',retrieved='2026-12-04',champions=rows),ensure_ascii=False,indent=2),encoding='utf-8')
 print(season,len(rows),'heroes and portraits validated')
