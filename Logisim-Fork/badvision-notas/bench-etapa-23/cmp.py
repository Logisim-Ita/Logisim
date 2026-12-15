import sys
from PIL import Image
import numpy as np
Image.MAX_IMAGE_PIXELS=None
A=np.asarray(Image.open(sys.argv[1]).convert('RGBA')); B=np.asarray(Image.open(sys.argv[2]).convert('RGBA'))
assert A.shape==B.shape,(A.shape,B.shape)
tot=nd=n2=n8=mx=0
for r in range(0,A.shape[0],512):
    d=np.abs(A[r:r+512].astype(np.int16)-B[r:r+512].astype(np.int16)).max(axis=2)
    tot+=d.size; nd+=int((d>0).sum()); n2+=int((d>2).sum()); n8+=int((d>8).sum()); mx=max(mx,int(d.max()))
print(f"  pixels={tot} differing={nd} (>2: {n2}, >8: {n8}) maxdiff={mx}")
