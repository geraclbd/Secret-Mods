from PIL import Image
import numpy as np,glob
X=[];Y=[]
for f in sorted(glob.glob('frames/*.png')):
 a=np.asarray(Image.open(f))[:,:,3]
 for t in (360,720,1080,1440,1800):
  if a[:,t-1:t+1].max()>50:X.append((f,t))
 for t in (396,792):
  if a[t-1:t+1,:].max()>50:Y.append((f,t))
print('X',len(X),X[:5],'Y',len(Y),Y[:5])
